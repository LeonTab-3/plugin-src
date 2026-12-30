package com.leontab.holograms;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class HologramsPlugin extends JavaPlugin implements Listener {

    private static final double LINE_HEIGHT = 0.27;

    private DataFile data;
    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "hologram");
        data = new DataFile(this, "holograms.yml");
        getServer().getPluginManager().registerEvents(this, this);
        // The worlds are ready after the first tick
        getServer().getScheduler().runTask(this, () -> data.yaml.getKeys(false).forEach(this::show));
    }

    @Override
    public void onDisable() {
        if (data != null) {
            data.yaml.getKeys(false).forEach(this::hide);
        }
    }

    private Location place(String name) {
        World world = getServer().getWorld(data.yaml.getString(name + ".world", ""));
        return world == null ? null : new Location(world, data.yaml.getDouble(name + ".x"),
                data.yaml.getDouble(name + ".y"), data.yaml.getDouble(name + ".z"));
    }

    private void setPlace(String name, Location place) {
        data.yaml.set(name + ".world", place.getWorld().getName());
        data.yaml.set(name + ".x", place.getX());
        data.yaml.set(name + ".y", place.getY() + 1.8);
        data.yaml.set(name + ".z", place.getZ());
    }

    private void hide(String name) {
        Location place = place(name);
        if (place != null) {
            for (Entity entity : place.getWorld().getNearbyEntities(place, 1, 12, 1)) {
                if (name.equals(entity.getPersistentDataContainer().get(key, PersistentDataType.STRING))) {
                    entity.remove();
                }
            }
        }
    }

    private void show(String name) {
        Location place = place(name);
        if (place == null || !place.getWorld().isChunkLoaded(place.getBlockX() >> 4, place.getBlockZ() >> 4)) {
            return;
        }
        hide(name);
        for (String line : data.yaml.getStringList(name + ".lines")) {
            ArmorStand stand = place.getWorld().spawn(place, ArmorStand.class);
            stand.setPersistent(false);
            stand.setVisible(false);
            stand.setMarker(true);
            stand.setGravity(false);
            stand.setCustomName(ChatColor.translateAlternateColorCodes('&', line));
            stand.setCustomNameVisible(true);
            stand.getPersistentDataContainer().set(key, PersistentDataType.STRING, name);
            place = place.clone().subtract(0, LINE_HEIGHT, 0);
        }
    }

    /** They are not saved with the world, so they come back when somebody gets near. */
    @EventHandler
    public void onLoad(ChunkLoadEvent event) {
        for (String name : data.yaml.getKeys(false)) {
            Location place = place(name);
            if (place != null && place.getWorld().equals(event.getWorld())
                    && place.getBlockX() >> 4 == event.getChunk().getX()
                    && place.getBlockZ() >> 4 == event.getChunk().getZ()) {
                getServer().getScheduler().runTask(this, () -> show(name));
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("list")) {
            Set<String> names = data.yaml.getKeys(false);
            sender.sendMessage(ChatColor.GOLD + (names.isEmpty() ? "There are no texts." : String.join(", ", names)));
            return true;
        }
        if (args.length < 2 || !(sender instanceof Player player)) {
            return false;
        }
        String name = args[1].toLowerCase(Locale.ROOT);
        String text = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
        String action = args[0].toLowerCase(Locale.ROOT);
        boolean isNew = action.equals("create");
        if (!name.matches("[a-z0-9_-]{1,30}")) {
            player.sendMessage(ChatColor.RED + "Use only letters and numbers for the name.");
            return true;
        } else if (isNew == data.yaml.contains(name)) {
            player.sendMessage(ChatColor.RED + (isNew ? "This name is taken." : "There is no text with this name."));
            return true;
        }
        List<String> lines = data.yaml.getStringList(name + ".lines");
        switch (action) {
            case "create", "line" -> {
                if (text.isBlank() || lines.size() >= 20) {
                    return false;
                }
                if (isNew) {
                    setPlace(name, player.getLocation());
                }
                lines.add(text);
                data.yaml.set(name + ".lines", lines);
            }
            case "move" -> {
                hide(name);
                setPlace(name, player.getLocation());
            }
            case "delete" -> {
                hide(name);
                data.yaml.set(name, null);
            }
            default -> {
                return false;
            }
        }
        data.save();
        show(name);
        player.sendMessage(ChatColor.GREEN + "Done.");
        return true;
    }
}
