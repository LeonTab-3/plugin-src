package com.leontab.flare;

import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Map;

public class FlarePlugin extends JavaPlugin implements Listener {

    private static final List<String> WAYS = List.of("south", "southwest", "west", "northwest", "north", "northeast",
            "east", "southeast");

    private SpecialItem flare;
    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "harmless");
        flare = new SpecialItem(this, "flare", Material.FIREWORK_ROCKET, "Flare", "Right-click to call for help")
                .craftedFrom(3, " D ", " P ", " G ", Map.of('D', Material.RED_DYE, 'P', Material.PAPER, 'G',
                        Material.GUNPOWDER));
        new RightClick(this, flare, 5, this::fire);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return flare.give(sender, args);
    }

    /** Where the target is, seen from the other place. */
    static String wayTo(Location from, Location target) {
        double angle = Math.toDegrees(Math.atan2(from.getX() - target.getX(), target.getZ() - from.getZ()));
        return WAYS.get(Math.floorMod(Math.round(angle / 45), 8));
    }

    private void fire(Player player) {
        if (player.getGameMode() != GameMode.CREATIVE) {
            ItemStack item = player.getInventory().getItemInMainHand();
            item.setAmount(item.getAmount() - 1);
            player.getInventory().setItemInMainHand(item.getAmount() > 0 ? item : null);
        }
        Firework firework = player.getWorld().spawn(player.getLocation().add(0, 2, 0), Firework.class);
        FireworkMeta meta = firework.getFireworkMeta();
        meta.addEffect(FireworkEffect.builder().with(FireworkEffect.Type.BALL_LARGE).withColor(Color.RED).trail(true)
                .withFade(Color.ORANGE).build());
        meta.setPower(3);
        firework.setFireworkMeta(meta);
        firework.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        for (Player other : player.getWorld().getPlayers()) {
            if (other.equals(player)) {
                other.sendMessage(ChatColor.RED + "Your flare rises into the sky.");
                continue;
            }
            int distance = (int) other.getLocation().distance(player.getLocation());
            other.sendMessage(ChatColor.RED + player.getName() + " fired a flare, " + distance + " blocks to the "
                    + wayTo(other.getLocation(), player.getLocation()) + ".");
            other.playSound(other.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1, 0.6f);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager().getPersistentDataContainer().has(key, PersistentDataType.BYTE)) {
            event.setCancelled(true);
        }
    }
}
