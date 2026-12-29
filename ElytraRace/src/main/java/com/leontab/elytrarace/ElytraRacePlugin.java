package com.leontab.elytrarace;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class ElytraRacePlugin extends JavaPlugin implements Listener {

    private static final int SHOWN_TIMES = 5;
    private static final int POINTS = 32;

    private record Run(long startedAt, int nextRing) {
    }

    private final List<Ring> rings = new ArrayList<>();
    private final Map<UUID, Long> bestTimes = new HashMap<>(); // In milliseconds
    private final Map<UUID, Run> runs = new HashMap<>();
    private File dataFile;
    private double radius;
    private ItemStack reward;
    // The tests set this to later times
    Clock clock = Clock.systemUTC();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        radius = Math.max(1, Math.min(20, getConfig().getDouble("radius", 4)));
        reward = parseReward(getConfig().getString("reward", "DIAMOND 3"));
        dataFile = new File(getDataFolder(), "race.yml");
        load();
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::showRings, 10, 10);
    }

    private ItemStack parseReward(String line) {
        String[] parts = line.trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        try {
            int amount = Integer.parseInt(parts[1]);
            if (material != null && material.isItem() && !material.isAir() && amount >= 1
                    && amount <= material.getMaxStackSize()) {
                return new ItemStack(material, amount);
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            // Handled below
        }
        getLogger().warning("The reward \"" + line + "\" in the config.yml is wrong, using DIAMOND 3.");
        return new ItemStack(Material.DIAMOND, 3);
    }

    Long bestTimeOf(Player player) {
        return bestTimes.get(player.getUniqueId());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            showTimes(sender);
            return true;
        }
        boolean add = args[0].equalsIgnoreCase("addring");
        if (args.length != 1 || !add && !args[0].equalsIgnoreCase("removering")) {
            return false;
        }
        if (!sender.hasPermission("elytrarace.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can build rings, because they need a place.");
        } else if (!add && rings.isEmpty()) {
            player.sendMessage(ChatColor.RED + "There are no rings.");
        } else {
            if (add) {
                rings.add(Ring.of(player.getEyeLocation()));
            } else {
                rings.remove(rings.size() - 1);
            }
            // The old times would not be fair on another course
            bestTimes.clear();
            runs.clear();
            save();
            player.sendMessage(ChatColor.GREEN + (add ? "The new ring is here. " : "The last ring is gone. ")
                    + "Rings: " + rings.size() + ". The best times start again.");
        }
        return true;
    }

    private void showTimes(CommandSender sender) {
        if (rings.size() < 2) {
            sender.sendMessage(ChatColor.YELLOW + "The race is not ready yet.");
            return;
        }
        Ring first = rings.get(0);
        sender.sendMessage(ChatColor.GOLD + "Fly through the first ring to begin: x " + Math.round(first.x()) + ", y "
                + Math.round(first.y()) + ", z " + Math.round(first.z()) + " in " + first.world());
        List<UUID> fastest = bestTimes.keySet().stream().sorted(Comparator.comparing(bestTimes::get))
                .limit(SHOWN_TIMES).toList();
        for (int i = 0; i < fastest.size(); i++) {
            String name = Bukkit.getOfflinePlayer(fastest.get(i)).getName();
            sender.sendMessage(ChatColor.YELLOW + "" + (i + 1) + ". " + (name == null ? "somebody" : name)
                    + ChatColor.GRAY + ": " + format(bestTimes.get(fastest.get(i))));
        }
    }

    private static String format(long millis) {
        return String.format(Locale.ROOT, "%d:%02d.%02d", millis / 60_000, millis / 1000 % 60, millis / 10 % 100);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Location to = event.getTo();
        if (rings.size() < 2 || to == null) {
            return;
        }
        Run run = runs.get(player.getUniqueId());
        if (!player.isGliding()) {
            if (run != null) {
                endRun(player, "You landed, so the race is over.");
            }
            return;
        }
        // The first ring always starts a new try
        if ((run == null || run.nextRing() > 1) && rings.get(0).isPassed(event.getFrom(), to, radius)) {
            runs.put(player.getUniqueId(), new Run(clock.millis(), 1));
            player.sendMessage(ChatColor.GREEN + "Go! Fly through " + (rings.size() - 1) + " more rings.");
        } else if (run != null && rings.get(run.nextRing()).isPassed(event.getFrom(), to, radius)) {
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);
            if (run.nextRing() == rings.size() - 1) {
                runs.remove(player.getUniqueId());
                finish(player, clock.millis() - run.startedAt());
            } else {
                runs.put(player.getUniqueId(), new Run(run.startedAt(), run.nextRing() + 1));
            }
        }
    }

    private void finish(Player player, long time) {
        Long own = bestTimeOf(player);
        boolean record = bestTimes.values().stream().allMatch(other -> time < other);
        player.sendMessage(ChatColor.GOLD + "You made it in " + format(time) + "!"
                + (own != null && own <= time ? " Your best time is " + format(own) + "." : ""));
        if (own == null || time < own) {
            bestTimes.put(player.getUniqueId(), time);
            save();
        }
        if (record) {
            Bukkit.broadcastMessage(ChatColor.GOLD + player.getName() + " has the new elytra record: " + format(time));
            for (ItemStack rest : player.getInventory().addItem(reward.clone()).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), rest);
            }
        }
    }

    private void endRun(Player player, String reason) {
        if (runs.remove(player.getUniqueId()) != null) {
            player.sendMessage(ChatColor.RED + reason);
        }
    }

    // Otherwise a teleport would be a shortcut
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        endRun(event.getPlayer(), "You teleported, so the race is over.");
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        runs.remove(event.getPlayer().getUniqueId());
    }

    /** Everyone in the air sees the ring that comes next. */
    private void showRings() {
        if (rings.isEmpty()) {
            return;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            Run run = runs.get(player.getUniqueId());
            // Admins see all rings while they build
            boolean building = player.hasPermission("elytrarace.manage") && player.isFlying();
            if (!building && !player.isGliding()) {
                continue;
            }
            for (Ring ring : building ? rings : List.of(rings.get(run == null ? 0 : run.nextRing()))) {
                if (player.getWorld().getName().equals(ring.world())) {
                    for (Location point : ring.edge(player.getWorld(), radius, POINTS)) {
                        player.spawnParticle(Particle.END_ROD, point, 1, 0, 0, 0, 0);
                    }
                }
            }
        }
    }

    private void load() {
        rings.clear();
        bestTimes.clear();
        YamlConfiguration data = read(dataFile);
        data.getStringList("rings").forEach(ring -> rings.add(Ring.parse(ring)));
        ConfigurationSection times = data.getConfigurationSection("times");
        if (times != null) {
            for (String id : times.getKeys(false)) {
                bestTimes.put(UUID.fromString(id), times.getLong(id));
            }
        }
    }

    private void save() {
        YamlConfiguration data = new YamlConfiguration();
        data.set("rings", rings.stream().map(Ring::toString).toList());
        bestTimes.forEach((id, time) -> data.set("times." + id, time));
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
