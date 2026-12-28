package com.leontab.reports;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ReportsPlugin extends JavaPlugin implements Listener {

    private static final long COOLDOWN_MILLIS = 30_000;
    private static final int MAX_REASON = 200;
    private static final int SHOWN = 10;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Map<UUID, Long> nextReport = new HashMap<>();
    private File file;
    private YamlConfiguration data; // "next" and "open.<number>.text"

    @Override
    public void onEnable() {
        file = new File(getDataFolder(), "reports.yml");
        data = YamlConfiguration.loadConfiguration(file);
        getServer().getPluginManager().registerEvents(this, this);
    }

    private void save() {
        try {
            data.save(file);
        } catch (IOException e) {
            getLogger().warning("Could not save the reports: " + e.getMessage());
        }
    }

    private List<String> openNumbers() {
        return data.isConfigurationSection("open")
                ? List.copyOf(data.getConfigurationSection("open").getKeys(false)) : List.of();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equals("report")) {
            if (args.length < 2) {
                return false;
            }
            if (sender instanceof Player player) {
                report(player, args[0], String.join(" ", List.of(args).subList(1, args.length)));
            } else {
                sender.sendMessage("Only players can report somebody.");
            }
            return true;
        }
        if (args.length == 0) {
            list(sender);
            return true;
        }
        if (args.length != 2 || !args[0].equalsIgnoreCase("close")) {
            return false;
        }
        // Compared with the list, because a dot in the text would lead somewhere else in the file
        if (openNumbers().contains(args[1])) {
            data.set("open." + args[1], null);
            save();
            sender.sendMessage(ChatColor.GREEN + "Report " + args[1] + " is closed.");
        } else {
            sender.sendMessage(ChatColor.RED + "There is no open report " + args[1] + ".");
        }
        return true;
    }

    private void report(Player player, String name, String reason) {
        long now = System.currentTimeMillis();
        long next = nextReport.getOrDefault(player.getUniqueId(), 0L);
        // Players who just left can still be reported
        Player target = Bukkit.getPlayerExact(name);
        if (target != null && player.canSee(target)) {
            name = target.getName();
        } else {
            String searched = name;
            name = List.of(Bukkit.getOfflinePlayers()).stream().map(other -> other.getName())
                    .filter(searched::equalsIgnoreCase).findFirst().orElse(null);
        }
        if (name == null) {
            player.sendMessage(ChatColor.RED + "This player was never here.");
        } else if (name.equals(player.getName())) {
            player.sendMessage(ChatColor.RED + "You cannot report yourself.");
        } else if (next > now) {
            player.sendMessage(ChatColor.RED + "Wait " + (next - now + 999) / 1000 + " seconds.");
        } else if (reason.length() > MAX_REASON) {
            player.sendMessage(ChatColor.RED + "Use at most " + MAX_REASON + " letters.");
        } else {
            nextReport.put(player.getUniqueId(), now + COOLDOWN_MILLIS);
            int number = data.getInt("next", 1);
            data.set("next", number + 1);
            data.set("open." + number, LocalDateTime.now().format(TIME) + " " + player.getName() + " reported " + name
                    + ": " + reason);
            save();
            player.sendMessage(ChatColor.GREEN + "Thank you! The team will look at it.");
            String news = ChatColor.RED + player.getName() + " reported " + name + ": " + ChatColor.WHITE + reason;
            for (Player member : Bukkit.getOnlinePlayers()) {
                if (member.hasPermission("reports.view")) {
                    member.sendMessage(news);
                }
            }
        }
    }

    private void list(CommandSender sender) {
        List<String> numbers = openNumbers();
        if (numbers.isEmpty()) {
            sender.sendMessage(ChatColor.GREEN + "There are no open reports.");
            return;
        }
        // The oldest first
        for (String number : numbers.subList(0, Math.min(SHOWN, numbers.size()))) {
            sender.sendMessage(ChatColor.GOLD + number + ChatColor.WHITE + " " + data.getString("open." + number));
        }
        if (numbers.size() > SHOWN) {
            sender.sendMessage(ChatColor.GRAY + "And " + (numbers.size() - SHOWN) + " more.");
        }
        sender.sendMessage(ChatColor.YELLOW + "Done with one? /reports close <number>");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        int count = openNumbers().size();
        if (count > 0 && event.getPlayer().hasPermission("reports.view")) {
            event.getPlayer().sendMessage(ChatColor.RED + "Open reports: " + count + ". Look at them with /reports");
        }
    }
}
