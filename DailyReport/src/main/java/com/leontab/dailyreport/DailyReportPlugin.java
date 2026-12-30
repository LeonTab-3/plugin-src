package com.leontab.dailyreport;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.List;
import java.util.StringJoiner;
import java.util.logging.Level;

public class DailyReportPlugin extends JavaPlugin implements Listener {

    private static final List<String> NUMBERS = List.of("players", "new", "most-online", "messages", "deaths",
            "blocks-broken", "blocks-placed");

    private DataFile data;

    @Override
    public void onEnable() {
        data = new DataFile(this, "today.yml");
        if (!data.yaml.contains("day")) {
            data.yaml.set("day", LocalDate.now().toString());
        }
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> {
            check(LocalDate.now());
            data.save();
        }, 1200, 1200);
    }

    @Override
    public void onDisable() {
        if (data != null) {
            data.save();
        }
    }

    private void add(String number) {
        data.yaml.set(number, data.yaml.getInt(number) + 1);
    }

    void check(LocalDate today) {
        String day = data.yaml.getString("day");
        if (today.toString().equals(day)) {
            return;
        }
        File file = new File(getDataFolder(), "reports.csv");
        StringJoiner line = new StringJoiner(",", "", "\n").add(day);
        NUMBERS.forEach(number -> line.add("" + data.yaml.getInt(number)));
        try {
            getDataFolder().mkdirs();
            String text = file.exists() ? line.toString() : "day," + String.join(",", NUMBERS) + "\n" + line;
            Files.writeString(file.toPath(), text, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            getLogger().log(Level.WARNING, "The report could not be written", e);
            return; // The numbers stay until it works
        }
        List.copyOf(data.yaml.getKeys(false)).forEach(key -> data.yaml.set(key, null));
        data.yaml.set("day", today.toString());
        data.save();
        // Who is online at midnight was here on both days
        getServer().getOnlinePlayers().forEach(this::seen);
    }

    private void seen(Player player) {
        List<String> ids = data.yaml.getStringList("ids");
        if (!ids.contains(player.getUniqueId().toString())) {
            ids.add(player.getUniqueId().toString());
            data.yaml.set("ids", ids);
            data.yaml.set("players", ids.size());
        }
        data.yaml.set("most-online", Math.max(data.yaml.getInt("most-online"), getServer().getOnlinePlayers().size()));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        seen(event.getPlayer());
        if (!event.getPlayer().hasPlayedBefore()) {
            add("new");
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        if (event.isAsynchronous()) {
            getServer().getScheduler().runTask(this, () -> add("messages"));
        } else {
            add("messages");
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        add("deaths");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        add("blocks-broken");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        add("blocks-placed");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(ChatColor.GOLD + "Today until now:");
        NUMBERS.forEach(number -> sender.sendMessage(ChatColor.YELLOW + number.replace('-', ' ') + ": "
                + data.yaml.getInt(number)));
        return true;
    }
}
