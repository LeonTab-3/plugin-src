package com.leontab.treasurehunt;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.time.Clock;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

/** The chest is empty. Whoever touches it first gets the loot, and the old block comes back. */
public class TreasureHuntPlugin extends JavaPlugin implements Listener {

    private static final int TRIES = 20;
    private static final int DEPTH = 3;
    // Only such ground is replaced, so nothing that players built gets lost
    private static final Set<Material> GROUND = EnumSet.of(Material.DIRT, Material.STONE, Material.SAND,
            Material.SANDSTONE, Material.GRAVEL, Material.GRANITE, Material.DIORITE, Material.ANDESITE);

    private final Random random = new Random();
    private final List<ItemStack> loot = new ArrayList<>();
    private final Map<UUID, Long> lastHint = new HashMap<>();
    private Block treasure; // null = no hunt
    private Material oldGround;
    private File dataFile;
    // The tests set this to later times
    Clock clock = Clock.systemUTC();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loot.clear();
        for (String line : getConfig().getStringList("loot")) {
            ItemStack item = parseItem(line);
            if (item == null) {
                getLogger().warning("The loot \"" + line + "\" in the config.yml is wrong.");
            } else {
                loot.add(item);
            }
        }
        dataFile = new File(getDataFolder(), "treasure.yml");
        load();
        getServer().getPluginManager().registerEvents(this, this);
        long interval = Math.max(1, getConfig().getInt("interval-minutes", 60)) * 1200L;
        getServer().getScheduler().runTaskTimer(this, this::startAutomatically, interval, interval);
    }

    /** Reads a line such as "DIAMOND 4". Returns null when it is wrong. */
    private static ItemStack parseItem(String line) {
        String[] parts = line.trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        if (parts.length != 2 || material == null || material.isAir() || !material.isItem()) {
            return null;
        }
        try {
            int amount = Integer.parseInt(parts[1]);
            return amount >= 1 && amount <= material.getMaxStackSize() ? new ItemStack(material, amount) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    Block getTreasure() {
        return treasure;
    }

    private void startAutomatically() {
        if (Bukkit.getOnlinePlayers().size() < getConfig().getInt("min-players", 2)) {
            return;
        }
        if (treasure != null) {
            Bukkit.broadcastMessage(ChatColor.GRAY + "Nobody found the treasure. A new one is hidden somewhere else.");
            endHunt();
        }
        hide();
    }

    /** Returns false when there is no good place. */
    private boolean hide() {
        World world = Bukkit.getWorld(getConfig().getString("world", "world"));
        if (world == null) {
            getLogger().warning("There is no world called " + getConfig().getString("world") + ".");
            return false;
        }
        int radius = Math.max(10, getConfig().getInt("radius", 1000));
        for (int i = 0; i < TRIES; i++) {
            int x = world.getSpawnLocation().getBlockX() + random.nextInt(2 * radius + 1) - radius;
            int z = world.getSpawnLocation().getBlockZ() + random.nextInt(2 * radius + 1) - radius;
            Block block = world.getHighestBlockAt(x, z).getRelative(0, -DEPTH, 0);
            if (world.getWorldBorder().isInside(block.getLocation()) && GROUND.contains(block.getType())) {
                hideAt(block);
                return true;
            }
        }
        return false;
    }

    void hideAt(Block block) {
        treasure = block;
        oldGround = block.getType();
        // Saved first. After a crash the chest is found again and removed.
        save();
        block.setType(Material.CHEST);
        lastHint.clear();
        Bukkit.broadcastMessage(ChatColor.GOLD + "A treasure is buried somewhere in " + block.getWorld().getName()
                + "! Use /treasure to find out how close you are.");
    }

    private void endHunt() {
        if (treasure.getType() == Material.CHEST) {
            treasure.setType(oldGround);
        }
        treasure = null;
        save();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player) {
                giveHint(player);
            } else {
                sender.sendMessage("Only players can look for the treasure.");
            }
            return true;
        }
        boolean start = args[0].equalsIgnoreCase("start");
        if (args.length != 1 || !start && !args[0].equalsIgnoreCase("stop")) {
            return false;
        }
        if (!sender.hasPermission("treasurehunt.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (start == (treasure != null)) {
            sender.sendMessage(ChatColor.RED + (start ? "There already is a treasure." : "There is no treasure."));
        } else if (!start) {
            endHunt();
            Bukkit.broadcastMessage(ChatColor.YELLOW + "The treasure hunt was stopped.");
        } else if (!hide()) {
            sender.sendMessage(ChatColor.RED + "No good place was found. Try again.");
        }
        return true;
    }

    private void giveHint(Player player) {
        if (treasure == null) {
            player.sendMessage(ChatColor.RED + "There is no treasure right now.");
            return;
        }
        if (!player.getWorld().equals(treasure.getWorld())) {
            player.sendMessage(ChatColor.RED + "The treasure is in " + treasure.getWorld().getName() + ".");
            return;
        }
        long wait = getConfig().getInt("hint-seconds", 15) * 1000L;
        Long last = lastHint.get(player.getUniqueId());
        if (last != null && clock.millis() - last < wait) {
            player.sendMessage(ChatColor.RED + "Look around a bit before you ask again.");
            return;
        }
        lastHint.put(player.getUniqueId(), clock.millis());
        Location location = player.getLocation();
        player.sendMessage(describe(Math.hypot(location.getX() - treasure.getX() - 0.5,
                location.getZ() - treasure.getZ() - 0.5)));
    }

    /** The height does not count, so players know when to start digging. */
    static String describe(double distance) {
        if (distance < 5) {
            return ChatColor.DARK_RED + "Burning hot! Dig here!";
        }
        if (distance < 30) {
            return ChatColor.RED + "Very hot!";
        }
        if (distance < 100) {
            return ChatColor.GOLD + "Hot.";
        }
        if (distance < 250) {
            return ChatColor.YELLOW + "Warm.";
        }
        if (distance < 600) {
            return ChatColor.AQUA + "Cold.";
        }
        return ChatColor.BLUE + "Freezing cold.";
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        find(event, event.getBlock(), event.getPlayer());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onOpen(PlayerInteractEvent event) {
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            find(event, event.getClickedBlock(), event.getPlayer());
        }
    }

    private void find(Cancellable event, Block block, Player player) {
        if (treasure == null || !treasure.equals(block)) {
            return;
        }
        event.setCancelled(true);
        endHunt();
        Bukkit.broadcastMessage(ChatColor.GOLD + player.getName() + " found the treasure!");
        for (ItemStack item : loot) {
            // Whatever does not fit into the inventory falls on the ground
            for (ItemStack rest : player.getInventory().addItem(item.clone()).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().remove(treasure);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().remove(treasure);
    }

    // The hunt goes on after a restart
    private void load() {
        treasure = null;
        YamlConfiguration data = read(dataFile);
        World world = Bukkit.getWorld(data.getString("world", ""));
        Material ground = Material.matchMaterial(data.getString("ground", ""));
        if (world != null && ground != null) {
            treasure = world.getBlockAt(data.getInt("x"), data.getInt("y"), data.getInt("z"));
            oldGround = ground;
        }
    }

    private void save() {
        YamlConfiguration data = new YamlConfiguration();
        if (treasure != null) {
            data.set("world", treasure.getWorld().getName());
            data.set("x", treasure.getX());
            data.set("y", treasure.getY());
            data.set("z", treasure.getZ());
            data.set("ground", oldGround.name());
        }
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + dataFile, e);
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
