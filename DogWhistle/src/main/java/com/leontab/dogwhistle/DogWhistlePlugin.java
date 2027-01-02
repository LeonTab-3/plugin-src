package com.leontab.dogwhistle;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sittable;
import org.bukkit.entity.Tameable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Map;

public class DogWhistlePlugin extends JavaPlugin implements Listener {

    private SpecialItem whistle;
    private Cooldown cooldown;

    @Override
    public void onEnable() {
        cooldown = new Cooldown(3);
        whistle = new SpecialItem(this, "dogwhistle", Material.BONE, "Dog whistle", "Calls your pets")
                .craftedFrom(1, " B ", "BNB", " B ", Map.of('B', Material.BONE, 'N', Material.IRON_NUGGET));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return whistle.give(sender, args);
    }

    private static List<Tameable> petsOf(Player player) {
        return player.getWorld().getEntitiesByClass(Tameable.class).stream()
                // Horses are too big to come into a house
                .filter(pet -> pet.isTamed() && player.equals(pet.getOwner()) && pet instanceof Sittable).toList();
    }

    int call(Player player) {
        List<Tameable> pets = petsOf(player);
        for (Tameable pet : pets) {
            ((Sittable) pet).setSitting(false);
            pet.teleport(player.getLocation());
        }
        return pets.size();
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!event.getAction().name().startsWith("RIGHT_CLICK") || event.getHand() != EquipmentSlot.HAND
                || !whistle.is(event.getItem()) || !cooldown.use(player)) {
            return;
        }
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_FLUTE, 1, 2);
        if (player.isSneaking()) {
            List<Tameable> pets = petsOf(player);
            boolean sit = pets.stream().anyMatch(pet -> !((Sittable) pet).isSitting());
            pets.forEach(pet -> ((Sittable) pet).setSitting(sit));
            player.sendMessage(ChatColor.GREEN + (sit ? "All pets sit down." : "All pets stand up."));
        } else {
            int count = call(player);
            player.sendMessage(count == 0 ? ChatColor.YELLOW + "No pet hears you."
                    : ChatColor.GREEN + "" + count + (count == 1 ? " pet came." : " pets came."));
        }
    }

    /** Otherwise a click on a wolf would feed it with the whistle. */
    @EventHandler(ignoreCancelled = true)
    public void onFeed(PlayerInteractEntityEvent event) {
        if (whistle.is(event.getPlayer().getInventory().getItem(event.getHand()))) {
            event.setCancelled(true);
        }
    }
}
