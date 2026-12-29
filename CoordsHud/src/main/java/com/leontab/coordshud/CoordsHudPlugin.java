package com.leontab.coordshud;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class CoordsHudPlugin extends JavaPlugin {

    private static final String[] DIRECTIONS = {"South", "South-West", "West", "North-West", "North", "North-East",
            "East", "South-East"};

    private NamespacedKey wishKey; // On players: 1 = on, 0 = off, missing = never chosen
    private boolean onByDefault;
    private String format;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        wishKey = new NamespacedKey(this, "wish");
        onByDefault = getConfig().getBoolean("on-by-default", false);
        format = ChatColor.translateAlternateColorCodes('&', getConfig().getString("format", "{x} {y} {z}"));
        getServer().getScheduler().runTaskTimer(this, this::show, 10, 10);
    }

    boolean isOn(Player player) {
        Byte wish = player.getPersistentDataContainer().get(wishKey, PersistentDataType.BYTE);
        return wish == null ? onByDefault : wish == 1;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have coordinates.");
            return true;
        }
        if (args.length > 0) {
            return false;
        }
        boolean on = !isOn(player);
        player.getPersistentDataContainer().set(wishKey, PersistentDataType.BYTE, (byte) (on ? 1 : 0));
        player.sendMessage(on ? ChatColor.GREEN + "You see your coordinates now."
                : ChatColor.YELLOW + "You do not see your coordinates anymore.");
        return true;
    }

    private void show() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (isOn(player) && player.hasPermission("coordshud.use")) {
                String text = describe(player.getLocation(), player.getWorld().getTime(),
                        format.contains("{biome}") ? nameOf(player.getLocation()) : "");
                player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(text));
            }
        }
    }

    private static String nameOf(Location location) {
        String key = location.getBlock().getBiome().getKey().getKey().replace('_', ' ');
        return Character.toUpperCase(key.charAt(0)) + key.substring(1);
    }

    String describe(Location location, long time, String biome) {
        return format.replace("{x}", String.valueOf(location.getBlockX()))
                .replace("{y}", String.valueOf(location.getBlockY()))
                .replace("{z}", String.valueOf(location.getBlockZ()))
                .replace("{direction}", directionOf(location.getYaw()))
                .replace("{biome}", biome)
                .replace("{time}", clock(time));
    }

    static String directionOf(float yaw) {
        return DIRECTIONS[Math.floorMod(Math.round(yaw / 45), 8)];
    }

    /** The day of the game starts at 6 o'clock. */
    static String clock(long ticks) {
        long minutes = (ticks + 6000) % 24000 * 60 / 1000;
        return String.format("%02d:%02d", minutes / 60, minutes % 60);
    }
}
