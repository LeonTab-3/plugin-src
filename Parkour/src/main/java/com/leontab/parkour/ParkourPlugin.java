package com.leontab.parkour;

import com.leontab.parkour.Course.Point;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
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
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.time.Clock;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.logging.Level;

public class ParkourPlugin extends JavaPlugin implements Listener {

    private static class Run {
        private final Course course;
        private final long startMillis;
        private int checkpointsReached;
        private Location lastCheckpoint;

        Run(Course course, long startMillis, Location start) {
            this.course = course;
            this.startMillis = startMillis;
            this.lastCheckpoint = start;
        }
    }

    private final Map<String, Course> courses = new TreeMap<>();
    private final Map<UUID, Run> runs = new HashMap<>();
    private File dataFile;
    // The tests set this to later times
    Clock clock = Clock.systemUTC();

    @Override
    public void onEnable() {
        dataFile = new File(getDataFolder(), "courses.yml");
        load();
        getServer().getPluginManager().registerEvents(this, this);
    }

    boolean isRunning(Player player) {
        return runs.containsKey(player.getUniqueId());
    }

    Course getCourse(String name) {
        return courses.get(name);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.GOLD + (courses.isEmpty() ? "There are no parkours yet."
                    : "Parkours: " + String.join(", ", courses.keySet())));
            return true;
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        if (args.length == 2 && action.equals("top")) {
            showTop(sender, args[1].toLowerCase(Locale.ROOT));
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can do this.");
            return true;
        }
        if (args.length == 1 && action.equals("checkpoint")) {
            goToCheckpoint(player);
            return true;
        }
        if (args.length == 1 && action.equals("leave")) {
            player.sendMessage(runs.remove(player.getUniqueId()) == null
                    ? ChatColor.RED + "You are not in a parkour." : ChatColor.YELLOW + "You left the parkour.");
            return true;
        }
        if (args.length != 2) {
            return false;
        }
        if (!player.hasPermission("parkour.build")) {
            player.sendMessage(ChatColor.RED + "You are not allowed to do this.");
            return true;
        }
        return build(player, action, args[1].toLowerCase(Locale.ROOT));
    }

    private boolean build(Player player, String action, String name) {
        if (action.equals("create")) {
            // Other characters, such as dots, have a meaning in the data file
            if (!name.matches("[a-z0-9_-]{1,16}")) {
                player.sendMessage(ChatColor.RED + "A name has up to 16 letters, digits, - or _.");
            } else if (courses.containsKey(name)) {
                player.sendMessage(ChatColor.RED + "This parkour already exists.");
            } else {
                courses.put(name, new Course(name));
                save();
                player.sendMessage(ChatColor.GREEN + "Now stand on the first block and use /parkour start " + name
                        + ", then /parkour check and /parkour finish.");
            }
            return true;
        }
        if (!action.matches("start|check|finish|delete")) {
            return false;
        }
        Course course = courses.get(name);
        if (course == null) {
            player.sendMessage(ChatColor.RED + "There is no parkour called " + name + ".");
            return true;
        }
        Point here = Point.of(player.getLocation());
        switch (action) {
            case "start" -> course.start = here;
            case "check" -> course.checkpoints.add(here);
            case "finish" -> course.finish = here;
            default -> courses.remove(name);
        }
        // The old times do not count for a changed parkour
        course.bestMillis.clear();
        runs.values().removeIf(run -> run.course == course);
        save();
        player.sendMessage(ChatColor.GREEN + "Saved."
                + (course.isReady() || action.equals("delete") ? "" : " It works once it has a start and a finish."));
        return true;
    }

    private void showTop(CommandSender sender, String name) {
        Course course = courses.get(name);
        if (course == null || course.bestMillis.isEmpty()) {
            sender.sendMessage(ChatColor.RED + "There are no times for " + name + ".");
            return;
        }
        sender.sendMessage(ChatColor.GOLD + "Best times of " + name + ":");
        int place = 1;
        for (Map.Entry<UUID, Long> entry : course.top(10)) {
            sender.sendMessage(ChatColor.YELLOW + "" + place++ + ". " + Bukkit.getOfflinePlayer(entry.getKey()).getName()
                    + " " + Course.format(entry.getValue()));
        }
    }

    private void goToCheckpoint(Player player) {
        Run run = runs.get(player.getUniqueId());
        if (run == null) {
            player.sendMessage(ChatColor.RED + "You are not in a parkour.");
            return;
        }
        // Without this, onTeleport would end the run
        runs.remove(player.getUniqueId());
        player.setFallDistance(0);
        player.teleport(run.lastCheckpoint);
        runs.put(player.getUniqueId(), run);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Location to = event.getTo();
        if (to == null || Point.of(event.getFrom()).equals(Point.of(to))) {
            return;
        }
        Player player = event.getPlayer();
        Point here = Point.of(to);
        Run run = runs.get(player.getUniqueId());

        if (run != null && (player.isFlying() || player.isGliding() || player.isInsideVehicle())) {
            runs.remove(player.getUniqueId());
            player.sendMessage(ChatColor.RED + "Flying and riding are not allowed in a parkour.");
            return;
        }
        for (Course course : courses.values()) {
            if (course.isReady() && here.equals(course.start) && canRun(player)) {
                runs.put(player.getUniqueId(), new Run(course, clock.millis(), to.clone()));
                player.sendMessage(ChatColor.GREEN + "Go! " + course.name);
                return;
            }
        }
        if (run != null) {
            reachPoint(player, run, here, to);
        }
    }

    private static boolean canRun(Player player) {
        return !player.isFlying() && !player.isGliding() && !player.isInsideVehicle()
                && player.getGameMode() != GameMode.SPECTATOR;
    }

    private void reachPoint(Player player, Run run, Point here, Location location) {
        Course course = run.course;
        int total = course.checkpoints.size();
        if (run.checkpointsReached < total && here.equals(course.checkpoints.get(run.checkpointsReached))) {
            run.checkpointsReached++;
            run.lastCheckpoint = location.clone();
            player.sendMessage(ChatColor.GREEN + "Checkpoint " + run.checkpointsReached + " of " + total + " after "
                    + Course.format(clock.millis() - run.startMillis));
        } else if (here.equals(course.finish)) {
            if (run.checkpointsReached < total) {
                player.sendMessage(ChatColor.RED + "You missed checkpoint " + (run.checkpointsReached + 1) + ".");
            } else {
                finish(player, run);
            }
        }
    }

    private void finish(Player player, Run run) {
        runs.remove(player.getUniqueId());
        long time = clock.millis() - run.startMillis;
        Course course = run.course;
        Long old = course.bestMillis.get(player.getUniqueId());
        boolean record = course.bestMillis.values().stream().allMatch(best -> time < best);
        if (old == null || time < old) {
            course.bestMillis.put(player.getUniqueId(), time);
            save();
        }
        player.sendMessage(ChatColor.GOLD + "Finished in " + Course.format(time) + "!"
                + (old != null ? " Your best time before: " + Course.format(old) : ""));
        if (record) {
            Bukkit.broadcastMessage(ChatColor.GOLD + player.getName() + " has the best time in " + course.name + ": "
                    + Course.format(time));
        }
    }

    // Ender pearls and commands such as /home would be shortcuts
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        if (runs.remove(event.getPlayer().getUniqueId()) != null) {
            event.getPlayer().sendMessage(ChatColor.RED + "You teleported, so your run is over.");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        runs.remove(event.getPlayer().getUniqueId());
    }

    private void load() {
        courses.clear();
        YamlConfiguration data = read(dataFile);
        for (String name : data.getKeys(false)) {
            ConfigurationSection section = data.getConfigurationSection(name);
            Course course = new Course(name);
            course.start = section.contains("start") ? Point.parse(section.getString("start")) : null;
            course.finish = section.contains("finish") ? Point.parse(section.getString("finish")) : null;
            section.getStringList("checkpoints").forEach(text -> course.checkpoints.add(Point.parse(text)));
            ConfigurationSection times = section.getConfigurationSection("times");
            if (times != null) {
                times.getKeys(false).forEach(id -> course.bestMillis.put(UUID.fromString(id), times.getLong(id)));
            }
            courses.put(name, course);
        }
    }

    private void save() {
        YamlConfiguration data = new YamlConfiguration();
        for (Course course : courses.values()) {
            ConfigurationSection section = data.createSection(course.name);
            if (course.start != null) {
                section.set("start", course.start.toString());
            }
            if (course.finish != null) {
                section.set("finish", course.finish.toString());
            }
            section.set("checkpoints", course.checkpoints.stream().map(Point::toString).toList());
            course.bestMillis.forEach((id, time) -> section.set("times." + id, time));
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
