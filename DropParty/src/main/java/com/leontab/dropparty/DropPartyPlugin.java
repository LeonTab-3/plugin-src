package com.leontab.dropparty;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DropPartyPlugin extends JavaPlugin {

    private static final int COUNTDOWN_SECONDS = 10;
    private static final int MAX_HEIGHT = 6;

    private final Random random = new Random();
    private final List<ItemStack> items = new ArrayList<>();
    private int seconds;
    private int itemsPerSecond;
    private double radius;
    private int secondsPassed;
    private BukkitTask task; // null = no party

    @Override
    public void onEnable() {
        saveDefaultConfig();
        seconds = Math.max(1, Math.min(600, getConfig().getInt("seconds", 30)));
        itemsPerSecond = Math.max(1, Math.min(50, getConfig().getInt("items-per-second", 3)));
        radius = Math.max(0, Math.min(50, getConfig().getDouble("radius", 6)));
        for (String line : getConfig().getStringList("items")) {
            ItemStack item = parse(line);
            if (item == null) {
                getLogger().warning("The item \"" + line + "\" in the config.yml is wrong.");
            } else {
                items.add(item);
            }
        }
        if (items.isEmpty()) {
            items.add(new ItemStack(Material.DIAMOND));
        }
    }

    private static ItemStack parse(String line) {
        String[] parts = line.trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        try {
            int amount = parts.length == 1 ? 1 : Integer.parseInt(parts[1]);
            return material == null || !material.isItem() || material.isAir() || amount < 1
                    || amount > material.getMaxStackSize() ? null : new ItemStack(material, amount);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    boolean isRunning() {
        return task != null;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can start a drop party, because it needs a place.");
            return true;
        }
        boolean start = args.length == 1 && args[0].equalsIgnoreCase("start");
        if (!start && (args.length != 1 || !args[0].equalsIgnoreCase("stop"))) {
            return false;
        }
        if (start == isRunning()) {
            player.sendMessage(ChatColor.RED + (start ? "There already is a drop party." : "There is no drop party."));
        } else if (start) {
            start(player);
        } else {
            stop();
        }
        return true;
    }

    private void start(Player player) {
        Location middle = player.getLocation();
        secondsPassed = -COUNTDOWN_SECONDS;
        Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + "Drop party in " + COUNTDOWN_SECONDS + " seconds at x "
                + middle.getBlockX() + ", y " + middle.getBlockY() + ", z " + middle.getBlockZ() + "!");
        task = getServer().getScheduler().runTaskTimer(this, () -> everySecond(middle), 20, 20);
    }

    private void everySecond(Location middle) {
        secondsPassed++;
        if (secondsPassed <= 0) {
            return;
        }
        for (int i = 0; i < itemsPerSecond; i++) {
            // The root spreads the items evenly over the circle
            double distance = radius * Math.sqrt(random.nextDouble());
            double angle = random.nextDouble() * 2 * Math.PI;
            Location place = middle.clone().add(Math.cos(angle) * distance, 0, Math.sin(angle) * distance);
            place.setY(middle.getY() + freeHeight(place));
            middle.getWorld().dropItem(place, items.get(random.nextInt(items.size())).clone());
        }
        middle.getWorld().playSound(middle, Sound.ENTITY_ITEM_PICKUP, 1, 1);
        if (secondsPassed >= seconds) {
            stop();
        }
    }

    /** Items must not end up above the ceiling of a room. */
    private static int freeHeight(Location ground) {
        int height = 0;
        while (height < MAX_HEIGHT && !ground.getBlock().getRelative(0, height + 1, 0).getType().isSolid()) {
            height++;
        }
        return height;
    }

    private void stop() {
        task.cancel();
        task = null;
        Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + "The drop party is over.");
    }
}
