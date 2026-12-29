package com.leontab.hammer;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.TileState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

public class HammerPlugin extends JavaPlugin implements Listener {

    // Too much work for a hammer, unless it hits them directly
    private static final Set<Material> TOUGH = EnumSet.of(Material.OBSIDIAN, Material.CRYING_OBSIDIAN,
            Material.ANCIENT_DEBRIS, Material.NETHERITE_BLOCK, Material.RESPAWN_ANCHOR);

    private final List<NamespacedKey> recipes = new ArrayList<>();
    // The side of the block that every player hit last
    private final Map<UUID, BlockFace> sides = new HashMap<>();
    private NamespacedKey key;
    // The tests replace this
    Predicate<Material> isForPickaxes = type -> Tag.MINEABLE_PICKAXE.isTagged(type);
    private boolean working; // The hammer itself is breaking blocks right now

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "hammer");
        addRecipe("iron", Material.IRON_INGOT, createHammer(Material.IRON_PICKAXE, "Iron Hammer"));
        addRecipe("diamond", Material.DIAMOND, createHammer(Material.DIAMOND_PICKAXE, "Diamond Hammer"));
        getServer().getPluginManager().registerEvents(this, this);
    }

    // Otherwise a /reload would try to add the recipes a second time
    @Override
    public void onDisable() {
        recipes.forEach(getServer()::removeRecipe);
        recipes.clear();
    }

    private void addRecipe(String name, Material material, ItemStack result) {
        NamespacedKey recipeKey = new NamespacedKey(this, name);
        ShapedRecipe recipe = new ShapedRecipe(recipeKey, result);
        recipe.shape("MMM", "MSM", " S ");
        recipe.setIngredient('M', material);
        recipe.setIngredient('S', Material.STICK);
        getServer().addRecipe(recipe);
        recipes.add(recipeKey);
    }

    ItemStack createHammer(Material pickaxe, String name) {
        ItemStack hammer = new ItemStack(pickaxe);
        ItemMeta meta = hammer.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + name);
        meta.setLore(List.of(ChatColor.GRAY + "Mines 3x3 blocks", ChatColor.GRAY + "Sneak to mine only one"));
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        hammer.setItemMeta(meta);
        return hammer;
    }

    private boolean holdsHammer(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        return item.getType().name().endsWith("_PICKAXE")
                && item.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(ChatColor.GOLD + "Hammer: " + ChatColor.YELLOW + "craft it like a pickaxe, but with "
                + "five iron ingots or diamonds around the upper stick. It mines 3x3 blocks. Sneak to mine only one.");
        return true;
    }

    // Breaking a block does not say from which side, but the hit before it does
    @EventHandler(priority = EventPriority.MONITOR)
    public void onHit(PlayerInteractEvent event) {
        if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
            sides.put(event.getPlayer().getUniqueId(), event.getBlockFace());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        BlockFace side = sides.get(player.getUniqueId());
        if (working || side == null || player.isSneaking() || !player.hasPermission("hammer.use")
                || !holdsHammer(player) || !isForPickaxes.test(event.getBlock().getType())) {
            return;
        }
        Block middle = event.getBlock();
        Material type = middle.getType();
        // The server still works on the block in the middle
        getServer().getScheduler().runTask(this, () -> breakAround(player, middle, type, side));
    }

    private void breakAround(Player player, Block middle, Material type, BlockFace side) {
        working = true;
        try {
            for (Block block : around(middle, side)) {
                // The hammer wears off with every block and may break in between
                if (!player.isOnline() || !player.getWorld().equals(block.getWorld()) || !holdsHammer(player)) {
                    return;
                }
                if (canBreak(block, type)) {
                    // Also asks other plugins, for example whether the land is protected
                    player.breakBlock(block);
                }
            }
        } finally {
            working = false;
        }
    }

    private boolean canBreak(Block block, Material middle) {
        return isForPickaxes.test(block.getType())
                && (!TOUGH.contains(block.getType()) || block.getType() == middle)
                // Furnaces, spawners and everything else that contains something
                && !(block.getState() instanceof TileState);
    }

    /** The eight blocks around the middle, on the side that was hit. */
    static List<Block> around(Block middle, BlockFace side) {
        List<Block> blocks = new ArrayList<>();
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (a == 0 && b == 0) {
                    continue;
                }
                if (side.getModY() != 0) {
                    blocks.add(middle.getRelative(a, 0, b));
                } else if (side.getModX() != 0) {
                    blocks.add(middle.getRelative(0, a, b));
                } else {
                    blocks.add(middle.getRelative(a, b, 0));
                }
            }
        }
        return blocks;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        sides.remove(event.getPlayer().getUniqueId());
    }
}
