package com.leontab.wantedmob;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class WantedMobPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, Integer> kills = new HashMap<>();
    private final List<EntityType> monsters = new ArrayList<>();
    private long countedDay;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        for (String name : getConfig().getStringList("monsters")) {
            try {
                monsters.add(EntityType.valueOf(name.toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException e) {
                getLogger().warning("The monster \"" + name + "\" in the config.yml does not exist.");
            }
        }
        if (monsters.isEmpty()) {
            monsters.add(EntityType.ZOMBIE);
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Goes through all monsters before one comes again. */
    EntityType wantedOn(long day) {
        return monsters.get((int) Math.floorMod(day, (long) monsters.size()));
    }

    void count(Player player, EntityType type, long day) {
        if (type != wantedOn(day)) {
            return;
        }
        if (day != countedDay) {
            countedDay = day;
            kills.clear();
        }
        int needed = Math.max(1, getConfig().getInt("kills", 10));
        int now = kills.merge(player.getUniqueId(), 1, Integer::sum);
        if (now % needed == 0 && now / needed <= getConfig().getInt("times", 3)) {
            int diamonds = Math.max(0, Math.min(640, getConfig().getInt("diamonds", 3)));
            Diamonds.give(player, diamonds);
            player.sendMessage(ChatColor.GREEN + "Well done! You get " + diamonds + " diamonds.");
        }
    }

    @EventHandler
    public void onKill(EntityDeathEvent event) {
        if (event.getEntity().getKiller() != null) {
            count(event.getEntity().getKiller(), event.getEntityType(), LocalDate.now().toEpochDay());
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        long today = LocalDate.now().toEpochDay();
        int needed = Math.max(1, getConfig().getInt("kills", 10));
        int own = sender instanceof Player player && today == countedDay ? kills.getOrDefault(player.getUniqueId(), 0)
                : 0;
        sender.sendMessage(ChatColor.GOLD + "Wanted today: " + ChatColor.RED
                + wantedOn(today).getKey().getKey().replace('_', ' ') + ChatColor.GOLD + ". Every " + needed
                + " kills pay " + getConfig().getInt("diamonds", 3) + " diamonds. You have " + own + ".");
        return true;
    }
}
