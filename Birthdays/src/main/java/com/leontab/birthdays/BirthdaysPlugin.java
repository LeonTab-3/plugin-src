package com.leontab.birthdays;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;

public class BirthdaysPlugin extends JavaPlugin implements Listener {

    private DataFile data; // "<uuid>.name", ".date" as "MM-dd" and ".year": the last present

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "birthdays.yml");
        getServer().getPluginManager().registerEvents(this, this);
        // For players who are online at midnight
        getServer().getScheduler().runTaskTimer(this,
                () -> Bukkit.getOnlinePlayers().forEach(player -> celebrate(player, LocalDate.now())), 1200, 1200);
    }

    /** Returns how many days it takes until this day comes again. February 29 is celebrated on March 1. */
    static long daysUntil(String date, LocalDate today) {
        MonthDay day = MonthDay.parse("--" + date);
        LocalDate next = dayIn(day, today.getYear());
        return ChronoUnit.DAYS.between(today, next.isBefore(today) ? dayIn(day, today.getYear() + 1) : next);
    }

    private static LocalDate dayIn(MonthDay day, int year) {
        return day.isValidYear(year) ? day.atYear(year) : LocalDate.of(year, 3, 1);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        LocalDate today = LocalDate.now();
        if (args.length == 0) {
            sender.sendMessage(ChatColor.GOLD + "The next birthdays:");
            data.yaml.getKeys(false).stream()
                    .sorted(Comparator.comparingLong(id -> daysUntil(data.yaml.getString(id + ".date"),
                    today))).limit(5)
                    .forEach(id -> sender.sendMessage(ChatColor.YELLOW + data.yaml.getString(id + ".name")
                            + ChatColor.WHITE + " in " + daysUntil(data.yaml.getString(id + ".date"), today)
                            + " days"));
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have a birthday.");
            return true;
        }
        if (args.length != 2 || !args[0].matches("[0-9]{1,2}") || !args[1].matches("[0-9]{1,2}")) {
            return false;
        }
        String id = player.getUniqueId().toString();
        if (data.yaml.contains(id)) {
            player.sendMessage(ChatColor.RED + "You already told your birthday.");
            return true;
        }
        try {
            // "--02-29" without the "--"
            String date = MonthDay.of(Integer.parseInt(args[1]), Integer.parseInt(args[0])).toString().substring(2);
            data.yaml.set(id + ".name", player.getName());
            data.yaml.set(id + ".date", date);
            // Nobody gets a present by choosing today
            data.yaml.set(id + ".year", daysUntil(date, today) == 0 ? today.getYear() : 0);
            data.save();
            player.sendMessage(ChatColor.GREEN + "Saved! It is in " + daysUntil(date, today) + " days.");
        } catch (DateTimeException e) {
            player.sendMessage(ChatColor.RED + "This day does not exist.");
        }
        return true;
    }

    void celebrate(Player player, LocalDate today) {
        String id = player.getUniqueId().toString();
        if (!data.yaml.contains(id) || daysUntil(data.yaml.getString(id + ".date"), today) != 0
                || data.yaml.getInt(id + ".year") == today.getYear()) {
            return;
        }
        data.yaml.set(id + ".year", today.getYear());
        data.save();
        ItemStack present = Items.parse(this, getConfig().getString("present", ""));
        if (present != null) {
            Items.give(player, present);
        }
        Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + "Happy birthday, " + player.getName() + "!");
        for (Player other : Bukkit.getOnlinePlayers()) {
            other.playSound(other.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1, 1);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        celebrate(event.getPlayer(), LocalDate.now());
    }
}
