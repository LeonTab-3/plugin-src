package com.leontab.staffhours;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class StaffHoursPlugin extends JavaPlugin {

    private DataFile data;

    @Override
    public void onEnable() {
        data = new DataFile(this, "hours.yml");
        getServer().getScheduler().runTaskTimer(this, () -> count(LocalDate.now()), 1200, 1200);
    }

    @Override
    public void onDisable() {
        if (data != null) {
            data.save();
        }
    }

    /** The Monday of this week. */
    static LocalDate week(LocalDate day) {
        return day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    void count(LocalDate day) {
        String week = week(day).toString();
        String last = week(day).minusWeeks(1).toString();
        // Only two weeks are kept
        data.yaml.getKeys(false).stream().filter(key -> !key.equals(week) && !key.equals(last))
                .forEach(key -> data.yaml.set(key, null));
        boolean changed = false;
        for (Player player : getServer().getOnlinePlayers()) {
            if (player.hasPermission("staffhours.member")) {
                String path = week + "." + player.getUniqueId();
                data.yaml.set(path + ".name", player.getName());
                data.yaml.set(path + ".minutes", data.yaml.getInt(path + ".minutes") + 1);
                changed = true;
            }
        }
        if (changed) {
            data.save();
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        show(sender, "This week", week(LocalDate.now()));
        show(sender, "Last week", week(LocalDate.now()).minusWeeks(1));
        return true;
    }

    void show(CommandSender sender, String title, LocalDate week) {
        ConfigurationSection section = data.yaml.getConfigurationSection(week.toString());
        sender.sendMessage(ChatColor.GOLD + title + (section == null ? ": nobody" : ":"));
        if (section == null) {
            return;
        }
        List<String> ids = new ArrayList<>(section.getKeys(false));
        ids.sort(Comparator.comparingInt((String id) -> -section.getInt(id + ".minutes")));
        for (String id : ids) {
            sender.sendMessage(ChatColor.YELLOW + section.getString(id + ".name") + ": "
                    + Times.format(section.getInt(id + ".minutes") * 60_000L));
        }
    }
}
