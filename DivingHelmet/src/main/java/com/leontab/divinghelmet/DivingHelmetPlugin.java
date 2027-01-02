package com.leontab.divinghelmet;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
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
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Map;
import java.util.Set;

public class DivingHelmetPlugin extends JavaPlugin implements Listener {

    // Plants that only grow under water are water too
    private static final Set<Material> WATER = Set.of(Material.WATER, Material.BUBBLE_COLUMN, Material.SEAGRASS,
            Material.TALL_SEAGRASS, Material.KELP, Material.KELP_PLANT);

    private SpecialItem helmet;

    @Override
    public void onEnable() {
        // Glass can not be worn by a click, but by the menu or by right-clicking with this plugin
        helmet = new SpecialItem(this, "divinghelmet", Material.GLASS, "Diving helmet", "Right-click to put it on",
                "Breathe and work faster under water").craftedFrom(1, "CCC", "CGC", " C ",
                Map.of('C', Material.COPPER_INGOT, 'G', Material.GLASS));
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::help), 20, 20);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return helmet.give(sender, args);
    }

    private void help(Player player) {
        if (helmet.is(player.getInventory().getHelmet())
                && WATER.contains(player.getEyeLocation().getBlock().getType())) {
            player.setRemainingAir(player.getMaximumAir());
            player.addPotionEffect(new PotionEffect(PotionEffectType.CONDUIT_POWER, 60, 0, true, false, false));
        }
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!helmet.is(event.getItem()) || event.getHand() != EquipmentSlot.HAND
                || event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        event.setCancelled(true);
        ItemStack old = player.getInventory().getHelmet();
        if (old != null && !old.getType().isAir()) {
            player.sendMessage(ChatColor.RED + "Take off your helmet first.");
            return;
        }
        ItemStack held = event.getItem().clone();
        ItemStack worn = held.clone();
        worn.setAmount(1);
        held.setAmount(held.getAmount() - 1);
        player.getInventory().setItemInMainHand(held.getAmount() > 0 ? held : null);
        player.getInventory().setHelmet(worn);
    }

    /** Nobody should lose it by building with it. */
    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (helmet.is(event.getItemInHand())) {
            event.setCancelled(true);
        }
    }
}
