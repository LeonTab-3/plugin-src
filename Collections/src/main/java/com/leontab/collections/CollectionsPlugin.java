package com.leontab.collections;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CollectionsPlugin extends JavaPlugin implements Listener {

    static final List<Material> KINDS = List.of(Material.COBBLESTONE, Material.COAL, Material.RAW_IRON,
            Material.RAW_COPPER, Material.RAW_GOLD, Material.REDSTONE, Material.LAPIS_LAZULI, Material.DIAMOND,
            Material.EMERALD, Material.QUARTZ, Material.OBSIDIAN, Material.OAK_LOG, Material.SPRUCE_LOG,
            Material.BIRCH_LOG, Material.JUNGLE_LOG, Material.WHEAT, Material.CARROT, Material.POTATO, Material.PUMPKIN,
            Material.MELON_SLICE, Material.SUGAR_CANE, Material.CACTUS, Material.NETHER_WART, Material.COCOA_BEANS,
            Material.ROTTEN_FLESH, Material.BONE, Material.STRING, Material.GUNPOWDER, Material.ENDER_PEARL,
            Material.BLAZE_ROD);

    // Blocks that players placed since the start would otherwise count again and again
    private final Set<Block> placed = new HashSet<>();
    private DataFile data; // "<uuid>.<MATERIAL>"
    private boolean changed;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "collections.yml");
        Menu.register(this);
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::save, 1200, 1200);
    }

    @Override
    public void onDisable() {
        if (data != null) {
            save();
        }
    }

    private void save() {
        if (changed) {
            changed = false;
            data.save();
        }
    }

    int amountOf(Player player, Material kind) {
        return data.yaml.getInt(player.getUniqueId() + "." + kind.name());
    }

    /** Returns how many steps are reached with this amount. */
    int stepsAt(int amount) {
        return (int) getConfig().getIntegerList("steps").stream().filter(step -> amount >= step).count();
    }

    void add(Player player, ItemStack item) {
        if (!KINDS.contains(item.getType())) {
            return;
        }
        int before = amountOf(player, item.getType());
        int now = before + item.getAmount();
        data.yaml.set(player.getUniqueId() + "." + item.getType().name(), now);
        changed = true;
        List<Integer> rewards = getConfig().getIntegerList("rewards");
        for (int step = stepsAt(before); step < stepsAt(now); step++) {
            int diamonds = step < rewards.size() ? Math.max(0, Math.min(640, rewards.get(step))) : 0;
            Diamonds.give(player, diamonds);
            player.sendMessage(ChatColor.GOLD + "Collection " + item.getType().getKey().getKey().replace('_', ' ')
                    + ": step " + (step + 1) + "! You get " + diamonds + " diamonds.");
        }
    }

    /** A young plant gives back what was planted, so it would count again and again. */
    static boolean isYoung(BlockData data) {
        return data instanceof Ageable plant && plant.getMaximumAge() < 15 && plant.getAge() < plant.getMaximumAge();
    }

    // Only things that come fresh out of the world count, so throwing items around does not help
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDrop(BlockDropItemEvent event) {
        if (!placed.remove(event.getBlock()) && !isYoung(event.getBlockState().getBlockData())) {
            event.getItems().forEach(item -> add(event.getPlayer(), item.getItemStack()));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        Material type = event.getBlock().getType();
        if (type == Material.WHEAT || type == Material.NETHER_WART) {
            return; // They grow before they are harvested
        }
        if (type.isOccluding() || KINDS.contains(type)) {
            placed.add(event.getBlock());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onKill(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer != null && !(event.getEntity() instanceof Player)) {
            List.copyOf(event.getDrops()).forEach(item -> add(killer, item));
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            new Overview(this, player).open(player);
        } else {
            sender.sendMessage("Only players can play.");
        }
        return true;
    }
}
