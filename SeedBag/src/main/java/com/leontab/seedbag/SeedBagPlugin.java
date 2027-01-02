package com.leontab.seedbag;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class SeedBagPlugin extends JavaPlugin implements Listener {

    private static final Map<Material, Material> PLANTS = Map.of(Material.WHEAT_SEEDS, Material.WHEAT, Material.CARROT,
            Material.CARROTS, Material.POTATO, Material.POTATOES, Material.BEETROOT_SEEDS, Material.BEETROOTS,
            Material.NETHER_WART, Material.NETHER_WART, Material.PUMPKIN_SEEDS, Material.PUMPKIN_STEM,
            Material.MELON_SEEDS, Material.MELON_STEM);

    private SpecialItem bag;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        bag = new SpecialItem(this, "seedbag", Material.RABBIT_HIDE, "Seed bag", "Seeds in the other hand, please")
                .craftedFrom(1, "L L", "LSL", "LLL", Map.of('L', Material.LEATHER, 'S', Material.WHEAT_SEEDS));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return bag.give(sender, args);
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND
                || !bag.is(event.getItem())) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        Material seed = player.getInventory().getItemInOffHand().getType();
        Material plant = PLANTS.get(seed);
        if (plant == null) {
            player.sendMessage(ChatColor.RED + "Hold seeds in your other hand.");
            return;
        }
        Material ground = seed == Material.NETHER_WART ? Material.SOUL_SAND : Material.FARMLAND;
        int radius = Math.max(0, Math.min(6, getConfig().getInt("radius", 2)));
        int planted = 0;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                Block field = event.getClickedBlock().getRelative(x, 0, z);
                Block place = field.getRelative(BlockFace.UP);
                boolean isFree = field.getType() == ground && place.getType().isAir();
                // The other hand comes last, so it is only empty when all seeds are gone
                if (isFree && player.getInventory().getItemInOffHand().getType() == seed
                        && mayPlant(player, field, place, seed)) {
                    place.setType(plant);
                    planted++;
                    if (player.getGameMode() != GameMode.CREATIVE) {
                        take(player, seed);
                    }
                }
            }
        }
        if (planted > 0) {
            player.playSound(player.getLocation(), Sound.ITEM_CROP_PLANT, 1, 1);
        }
    }

    /** First from the inventory, so the other hand stays full for as long as possible. */
    private static void take(Player player, Material seed) {
        ItemStack one = new ItemStack(seed);
        if (!player.getInventory().removeItem(one).isEmpty()) {
            ItemStack hand = player.getInventory().getItemInOffHand();
            hand.setAmount(hand.getAmount() - 1);
            player.getInventory().setItemInOffHand(hand.getAmount() > 0 ? hand : null);
        }
    }

    /** Asks the plugins that protect land. */
    private boolean mayPlant(Player player, Block field, Block place, Material seed) {
        BlockPlaceEvent event = new BlockPlaceEvent(place, place.getState(), field, new ItemStack(seed), player, true,
                EquipmentSlot.OFF_HAND);
        getServer().getPluginManager().callEvent(event);
        return !event.isCancelled() && event.canBuild();
    }
}
