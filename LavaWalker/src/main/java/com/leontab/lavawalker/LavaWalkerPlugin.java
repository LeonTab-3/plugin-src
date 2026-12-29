package com.leontab.lavawalker;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.Levelled;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.EntityBlockFormEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LavaWalkerPlugin extends JavaPlugin implements Listener {

    private static final int CHECK_TICKS = 2;
    private static final Material SOLID = Material.BASALT;

    private final Map<Block, Long> solid = new HashMap<>(); // When it turns into lava again
    private NamespacedKey key;
    private int radius;
    private int ticks;
    private long now; // In ticks since the start

    @Override
    public void onEnable() {
        saveDefaultConfig();
        radius = Math.max(1, Math.min(5, getConfig().getInt("radius", 2)));
        ticks = (int) (Math.max(1, Math.min(60, getConfig().getDouble("seconds", 3))) * 20);
        key = new NamespacedKey(this, "boots");
        ShapedRecipe recipe = new ShapedRecipe(key, mark(new ItemStack(Material.DIAMOND_BOOTS)));
        recipe.shape("OBO", "OMO");
        recipe.setIngredient('O', Material.OBSIDIAN);
        recipe.setIngredient('B', Material.DIAMOND_BOOTS);
        recipe.setIngredient('M', Material.MAGMA_CREAM);
        getServer().addRecipe(recipe);
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::check, CHECK_TICKS, CHECK_TICKS);
    }

    @Override
    public void onDisable() {
        solid.keySet().forEach(LavaWalkerPlugin::melt);
        solid.clear();
        // Otherwise a /reload would try to add the recipe a second time
        getServer().removeRecipe(key);
    }

    /** Returns a copy of these boots that can walk over lava. */
    ItemStack mark(ItemStack boots) {
        ItemStack marked = boots.clone();
        ItemMeta meta = marked.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Lava Boots");
        meta.setLore(List.of(ChatColor.GRAY + "Walk over lava"));
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        marked.setItemMeta(meta);
        return marked;
    }

    private boolean isMarked(ItemStack boots) {
        return boots != null && boots.hasItemMeta()
                && boots.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(ChatColor.GOLD + "Lava Boots: " + ChatColor.YELLOW + "craft them from diamond boots with "
                + "a magma cream below and obsidian on both sides of the two. Then step onto lava from the shore.");
        return true;
    }

    // The boots keep their enchantments and their damage
    @EventHandler
    public void onPrepare(PrepareItemCraftEvent event) {
        if (!isMarked(event.getInventory().getResult())) {
            return;
        }
        for (ItemStack item : event.getInventory().getMatrix()) {
            if (item != null && item.getType() == Material.DIAMOND_BOOTS) {
                ItemStack single = item.clone();
                single.setAmount(1);
                event.getInventory().setResult(mark(single));
            }
        }
    }

    private void check() {
        now += CHECK_TICKS;
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (isMarked(player.getInventory().getBoots()) && player.isOnGround() && !player.isDead()
                    && player.getGameMode() != GameMode.SPECTATOR && player.hasPermission("lavawalker.use")) {
                harden(player);
            }
        }
        solid.entrySet().removeIf(entry -> {
            if (entry.getValue() > now) {
                return false;
            }
            melt(entry.getKey());
            return true;
        });
    }

    private void harden(Player player) {
        Block below = player.getLocation().getBlock().getRelative(BlockFace.DOWN);
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                // A bit more than the radius, otherwise the corners would be missing
                if (x * x + z * z > radius * radius + 1) {
                    continue;
                }
                Block block = below.getRelative(x, 0, z);
                if (solid.containsKey(block)) {
                    solid.put(block, now + ticks);
                } else if (isStillLava(block) && block.getRelative(BlockFace.UP).getType().isAir()
                        && mayHarden(player, block)) {
                    block.setType(SOLID);
                    solid.put(block, now + ticks);
                }
            }
        }
    }

    /** Flowing lava would come back as a source, so nobody could ever get rid of it. */
    private static boolean isStillLava(Block block) {
        return block.getType() == Material.LAVA
                && !(block.getBlockData() instanceof Levelled lava && lava.getLevel() != 0);
    }

    /** Asks the plugins that protect areas. */
    private boolean mayHarden(Player player, Block block) {
        BlockState state = block.getState();
        state.setType(SOLID);
        EntityBlockFormEvent event = new EntityBlockFormEvent(player, block, state);
        getServer().getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    private static void melt(Block block) {
        if (block.getType() == SOLID) {
            block.setType(Material.LAVA);
        }
    }

    // Otherwise everybody could take the blocks, or they would melt somewhere else
    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (solid.containsKey(event.getBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onExtend(BlockPistonExtendEvent event) {
        if (event.getBlocks().stream().anyMatch(solid::containsKey)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onRetract(BlockPistonRetractEvent event) {
        if (event.getBlocks().stream().anyMatch(solid::containsKey)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(solid::containsKey);
    }

    @EventHandler(ignoreCancelled = true)
    public void onExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(solid::containsKey);
    }
}
