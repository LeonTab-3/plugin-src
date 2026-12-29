package com.leontab.mines;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.logging.Level;

public class MinesPlugin extends JavaPlugin implements Listener {

    private static final int MAX_RADIUS = 20;
    private static final int MAX_DEPTH = 40;

    private final Random random = new Random();
    private final Map<String, Mine> mines = new TreeMap<>();
    private final Map<String, Integer> mined = new HashMap<>(); // Blocks since the last time it was filled
    private final Map<Material, Integer> blocks = new EnumMap<>(Material.class);
    private int totalWeight;
    private int resetPercent;
    private File dataFile;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        readBlocks();
        resetPercent = Math.max(0, Math.min(99, getConfig().getInt("reset-percent", 30)));
        dataFile = new File(getDataFolder(), "mines.yml");
        readMines();
        getServer().getPluginManager().registerEvents(this, this);
        long ticks = Math.max(0, getConfig().getLong("reset-minutes", 15)) * 60 * 20;
        if (ticks > 0) {
            getServer().getScheduler().runTaskTimer(this, () -> List.copyOf(mines.keySet()).forEach(this::fill),
                    ticks, ticks);
        }
    }

    private void readBlocks() {
        ConfigurationSection section = getConfig().getConfigurationSection("blocks");
        if (section != null) {
            for (String name : section.getKeys(false)) {
                Material material = Material.matchMaterial(name);
                int weight = section.getInt(name);
                if (material == null || !material.isBlock() || weight < 1 || weight > 1_000_000) {
                    getLogger().warning("The block \"" + name + "\" in the config.yml is wrong.");
                } else {
                    blocks.put(material, weight);
                }
            }
        }
        if (blocks.isEmpty()) {
            blocks.put(Material.STONE, 1);
        }
        totalWeight = blocks.values().stream().mapToInt(Integer::intValue).sum();
    }

    private void readMines() {
        YamlConfiguration data = read(dataFile);
        for (String name : data.getKeys(false)) {
            mines.put(name, new Mine(data.getString(name + ".world", ""), data.getInt(name + ".x"),
                    data.getInt(name + ".z"), data.getInt(name + ".top"), data.getInt(name + ".radius"),
                    data.getInt(name + ".depth")));
        }
    }

    private void save(CommandSender sender) {
        YamlConfiguration data = new YamlConfiguration();
        mines.forEach((name, mine) -> {
            data.set(name + ".world", mine.world());
            data.set(name + ".x", mine.x());
            data.set(name + ".z", mine.z());
            data.set(name + ".top", mine.top());
            data.set(name + ".radius", mine.radius());
            data.set(name + ".depth", mine.depth());
        });
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + dataFile, e);
            sender.sendMessage(ChatColor.RED + "The mines could not be saved, so this is lost after a restart.");
        }
    }

    Map<String, Mine> getMines() {
        return mines;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String action = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        if (action.equals("list") && args.length == 1) {
            sender.sendMessage(mines.isEmpty() ? ChatColor.YELLOW + "There are no mines yet."
                    : ChatColor.GOLD + "Mines: " + ChatColor.YELLOW + String.join(", ", mines.keySet()));
            return true;
        }
        if (action.equals("create") && args.length == 4) {
            if (sender instanceof Player player) {
                return create(player, args[1].toLowerCase(Locale.ROOT), args[2], args[3]);
            }
            sender.sendMessage("Only players can create a mine, because it needs a place.");
            return true;
        }
        if (args.length != 2 || !action.equals("reset") && !action.equals("delete")) {
            return false;
        }
        String name = args[1].toLowerCase(Locale.ROOT);
        if (!mines.containsKey(name)) {
            sender.sendMessage(ChatColor.RED + "There is no mine called " + args[1] + ".");
        } else if (action.equals("delete")) {
            mines.remove(name);
            mined.remove(name);
            save(sender);
            sender.sendMessage(ChatColor.YELLOW + "The mine " + name + " is not filled anymore. Its blocks stay.");
        } else if (fill(name)) {
            sender.sendMessage(ChatColor.GREEN + "The mine " + name + " is full again.");
        } else {
            sender.sendMessage(ChatColor.RED + "The world of this mine is not loaded.");
        }
        return true;
    }

    private boolean create(Player player, String name, String radiusText, String depthText) {
        int radius;
        int depth;
        try {
            radius = Integer.parseInt(radiusText);
            depth = Integer.parseInt(depthText);
        } catch (NumberFormatException e) {
            return false;
        }
        // The top layer is the one that the player stands on
        Location feet = player.getLocation();
        Mine mine = new Mine(feet.getWorld().getName(), feet.getBlockX(), feet.getBlockZ(), feet.getBlockY() - 1,
                radius, depth);
        if (!name.matches("[a-z0-9_-]{1,20}")) {
            player.sendMessage(ChatColor.RED + "The name can only have letters, numbers, _ and -.");
        } else if (mines.containsKey(name)) {
            player.sendMessage(ChatColor.RED + "There already is a mine called " + name + ".");
        } else if (radius < 1 || radius > MAX_RADIUS || depth < 1 || depth > MAX_DEPTH) {
            player.sendMessage(ChatColor.RED + "The radius can be 1 to " + MAX_RADIUS + " and the depth 1 to "
                    + MAX_DEPTH + ".");
        } else if (mine.top() - depth + 1 < feet.getWorld().getMinHeight()
                || mine.top() >= feet.getWorld().getMaxHeight()) {
            player.sendMessage(ChatColor.RED + "The world is not deep enough here.");
        } else if (mines.values().stream().anyMatch(mine::overlaps)) {
            player.sendMessage(ChatColor.RED + "Here already is another mine.");
        } else {
            mines.put(name, mine);
            save(player);
            fill(name);
            player.sendMessage(ChatColor.GREEN + "The mine " + name + " is ready.");
        }
        return true;
    }

    /** Returns false if the world is not loaded. */
    private boolean fill(String name) {
        Mine mine = mines.get(name);
        World world = mine == null ? null : Bukkit.getWorld(mine.world());
        if (world == null) {
            return false;
        }
        mined.remove(name);
        // First, so that nobody is stuck inside of the blocks
        for (Player player : world.getPlayers()) {
            if (mine.contains(player.getLocation()) && !player.isDead()) {
                Location above = player.getLocation();
                above.setY(mine.top() + 1);
                player.leaveVehicle();
                player.setFallDistance(0);
                player.teleport(above);
                player.sendMessage(ChatColor.YELLOW + "The mine " + name + " is full again.");
            }
        }
        for (Block block : mine.blocks(world)) {
            block.setType(randomBlock(), false);
        }
        return true;
    }

    private Material randomBlock() {
        int number = random.nextInt(totalWeight);
        for (Map.Entry<Material, Integer> entry : blocks.entrySet()) {
            number -= entry.getValue();
            if (number < 0) {
                return entry.getKey();
            }
        }
        throw new IllegalStateException("The weights are wrong");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        for (Map.Entry<String, Mine> entry : mines.entrySet()) {
            Mine mine = entry.getValue();
            if (!mine.contains(event.getBlock().getLocation())) {
                continue;
            }
            String name = entry.getKey();
            int count = mined.merge(name, 1, Integer::sum);
            if ((mine.size() - count) * 100L < (long) mine.size() * resetPercent) {
                // The server still works on this block
                getServer().getScheduler().runTask(this, () -> {
                    if (mined.containsKey(name)) {
                        fill(name);
                    }
                });
            }
            return;
        }
    }

    /** A damaged file is kept under another name, because the next save would overwrite it. */
    private YamlConfiguration read(File file) {
        YamlConfiguration data = new YamlConfiguration();
        if (!file.exists()) {
            return data;
        }
        try {
            data.load(file);
        } catch (IOException e) {
            // The file may be fine, so nothing may overwrite it. This stops the plugin.
            throw new IllegalStateException("Could not read " + file, e);
        } catch (InvalidConfigurationException e) {
            File copy = new File(file.getPath() + ".broken-" + System.currentTimeMillis());
            if (!file.renameTo(copy)) {
                throw new IllegalStateException("Could not read " + file + " and not rename it", e);
            }
            getLogger().log(Level.SEVERE, "Could not read " + file + ". It is kept as " + copy.getName() + ".", e);
        }
        return data;
    }
}
