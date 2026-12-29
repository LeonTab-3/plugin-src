package com.leontab.stafftools;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

public class StaffToolsPlugin extends JavaPlugin implements Listener {

    private static final String STAFF = "stafftools.staff";
    private static final long REPORT_WAIT_MILLIS = 60_000;

    private final List<String> reports = new ArrayList<>();
    private final Map<UUID, Long> lastReport = new HashMap<>();
    // Stays when a frozen player leaves, so leaving does not help them
    private final Set<UUID> frozen = new HashSet<>();
    private File dataFile;

    @Override
    public void onEnable() {
        dataFile = new File(getDataFolder(), "reports.yml");
        reports.clear();
        reports.addAll(read(dataFile).getStringList("reports"));
        getServer().getPluginManager().registerEvents(this, this);
    }

    List<String> getReports() {
        return reports;
    }

    private void tellStaff(String message) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.hasPermission(STAFF)) {
                player.sendMessage(message);
            }
        }
        getLogger().info(ChatColor.stripColor(message));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return switch (command.getName()) {
            case "report" -> args.length >= 2 && report(sender, args);
            case "reports" -> showOrClose(sender, args);
            case "staffchat" -> {
                if (args.length > 0) {
                    tellStaff(ChatColor.AQUA + "[Staff] " + sender.getName() + ": " + ChatColor.WHITE
                            + String.join(" ", args));
                }
                yield args.length > 0;
            }
            default -> args.length == 1 && freeze(sender, args[0]);
        };
    }

    private boolean report(CommandSender sender, String[] args) {
        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null || target.equals(sender)) {
            sender.sendMessage(ChatColor.RED + "No other player called " + args[0] + " is online.");
            return true;
        }
        if (sender instanceof Player player) {
            long now = System.currentTimeMillis();
            Long last = lastReport.get(player.getUniqueId());
            if (last != null && now - last < REPORT_WAIT_MILLIS) {
                player.sendMessage(ChatColor.RED + "Please wait a minute before your next report.");
                return true;
            }
            lastReport.put(player.getUniqueId(), now);
        }
        String text = target.getName() + ": " + String.join(" ", Arrays.copyOfRange(args, 1, args.length))
                + " (from " + sender.getName() + ")";
        reports.add(text);
        save();
        sender.sendMessage(ChatColor.GREEN + "Thank you, the staff can see your report now.");
        tellStaff(ChatColor.GOLD + "[Report] " + ChatColor.WHITE + text);
        return true;
    }

    private boolean showOrClose(CommandSender sender, String[] args) {
        if (args.length == 0) {
            if (reports.isEmpty()) {
                sender.sendMessage(ChatColor.GREEN + "There are no reports.");
            }
            for (int i = 0; i < reports.size(); i++) {
                sender.sendMessage(ChatColor.GOLD + "" + (i + 1) + ". " + ChatColor.WHITE + reports.get(i));
            }
            return true;
        }
        if (args.length != 2 || !args[0].equalsIgnoreCase("close")) {
            return false;
        }
        int number;
        try {
            number = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            number = 0;
        }
        if (number < 1 || number > reports.size()) {
            sender.sendMessage(ChatColor.RED + "There is no report with this number.");
            return true;
        }
        sender.sendMessage(ChatColor.GREEN + "Closed: " + reports.remove(number - 1));
        save();
        return true;
    }

    private void save() {
        YamlConfiguration data = new YamlConfiguration();
        data.set("reports", reports);
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + dataFile, e);
        }
    }

    private boolean freeze(CommandSender sender, String name) {
        Player target = Bukkit.getPlayerExact(name);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + name + " is not online.");
        } else if (frozen.remove(target.getUniqueId())) {
            target.sendMessage(ChatColor.GREEN + "You can move again.");
            tellStaff(ChatColor.AQUA + sender.getName() + " let " + target.getName() + " go.");
        } else if (target.hasPermission(STAFF)) {
            sender.sendMessage(ChatColor.RED + "You cannot freeze the staff.");
        } else {
            frozen.add(target.getUniqueId());
            target.sendMessage(ChatColor.RED + "The staff stopped you. Please do not leave and read the chat.");
            tellStaff(ChatColor.AQUA + sender.getName() + " froze " + target.getName() + ".");
        }
        return true;
    }

    private void cancelIfFrozen(Cancellable event, Player player) {
        if (frozen.contains(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();
        // Falling stays possible, otherwise the server would kick them for flying
        if (to != null && frozen.contains(event.getPlayer().getUniqueId())
                && (from.getX() != to.getX() || from.getZ() != to.getZ() || to.getY() > from.getY())) {
            Location back = from.clone();
            back.setY(Math.min(from.getY(), to.getY()));
            back.setYaw(to.getYaw());
            back.setPitch(to.getPitch());
            event.setTo(back);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        cancelIfFrozen(event, event.getPlayer());
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        cancelIfFrozen(event, event.getPlayer());
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onInteract(PlayerInteractEvent event) {
        cancelIfFrozen(event, event.getPlayer());
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        cancelIfFrozen(event, event.getPlayer());
    }

    // Frozen players cannot run away, so nothing may hurt them either
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            cancelIfFrozen(event, player);
        }
        if (event instanceof EntityDamageByEntityEvent byEntity && byEntity.getDamager() instanceof Player attacker) {
            cancelIfFrozen(event, attacker);
        }
    }

    // Commands such as /home would be a way out. Talking to the staff stays possible.
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onCommandUse(PlayerCommandPreprocessEvent event) {
        String command = event.getMessage().split(" ")[0].toLowerCase(Locale.ROOT);
        if (!command.matches("/(msg|tell|w|r|reply)")) {
            cancelIfFrozen(event, event.getPlayer());
            if (event.isCancelled()) {
                event.getPlayer().sendMessage(ChatColor.RED + "You cannot use this command now.");
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        if (frozen.contains(event.getPlayer().getUniqueId())) {
            tellStaff(ChatColor.RED + event.getPlayer().getName() + " left while frozen.");
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (frozen.contains(event.getPlayer().getUniqueId())) {
            tellStaff(ChatColor.AQUA + event.getPlayer().getName() + " is back and still frozen.");
        } else if (event.getPlayer().hasPermission(STAFF) && !reports.isEmpty()) {
            event.getPlayer().sendMessage(ChatColor.GOLD + "Open reports: " + reports.size() + ". See /reports.");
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
