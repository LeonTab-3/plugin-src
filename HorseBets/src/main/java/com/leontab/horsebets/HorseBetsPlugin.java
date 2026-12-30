package com.leontab.horsebets;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class HorseBetsPlugin extends JavaPlugin implements Listener {

    static final List<String> HORSES = List.of("Thunder", "Daisy", "Pepper", "Comet", "Biscuit");
    private static final int GOAL = 20;
    private static final int PAYS = 4;

    private record Bet(Player player, int horse, int diamonds) {
    }

    private final Map<UUID, Bet> bets = new LinkedHashMap<>();
    private BukkitTask race;
    private final int[] places = new int[HORSES.size()];
    private boolean isRunning;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        bets.values().forEach(bet -> Diamonds.give(bet.player, bet.diamonds));
        bets.clear();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can bet.");
            return true;
        }
        if (args.length == 0) {
            for (int i = 0; i < HORSES.size(); i++) {
                player.sendMessage(ChatColor.YELLOW + "" + (i + 1) + ". " + HORSES.get(i));
            }
            return true;
        }
        if (args.length != 2 || !args[0].matches("[1-5]") || !args[1].matches("[1-9][0-9]{0,3}")) {
            return false;
        }
        int diamonds = Integer.parseInt(args[1]);
        int most = Math.max(1, getConfig().getInt("max-bet", 32));
        if (isRunning) {
            player.sendMessage(ChatColor.RED + "The horses already run. Wait for the next race.");
        } else if (bets.containsKey(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "You already have a bet.");
        } else if (diamonds > most) {
            player.sendMessage(ChatColor.RED + "The highest bet is " + most + " diamonds.");
        } else if (!Diamonds.take(player, diamonds)) {
            player.sendMessage(ChatColor.RED + "You do not have so many diamonds.");
        } else {
            int horse = Integer.parseInt(args[0]) - 1;
            bets.put(player.getUniqueId(), new Bet(player, horse, diamonds));
            player.sendMessage(ChatColor.GREEN + "You bet " + diamonds + " on " + HORSES.get(horse) + ".");
            if (race == null) {
                int seconds = Math.max(5, Math.min(600, getConfig().getInt("wait-seconds", 30)));
                Bukkit.broadcastMessage(ChatColor.GOLD + "A horse race starts in " + seconds
                        + " seconds! Bet with /horsebet.");
                race = getServer().getScheduler().runTaskLater(this, this::start, seconds * 20L);
            }
        }
        return true;
    }

    private void start() {
        isRunning = true;
        Arrays.fill(places, 0);
        race = getServer().getScheduler().runTaskTimer(this, this::step, 20, 20);
    }

    private void step() {
        List<Integer> arrived = new ArrayList<>();
        for (int horse = 0; horse < places.length; horse++) {
            places[horse] += ThreadLocalRandom.current().nextInt(4);
            if (places[horse] >= GOAL) {
                arrived.add(horse);
            }
        }
        for (Bet bet : bets.values()) {
            bet.player.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                    new TextComponent(ChatColor.YELLOW + HORSES.get(bet.horse) + " " + track(places[bet.horse])));
        }
        if (!arrived.isEmpty()) {
            // Who is the furthest, and by chance if two are equal
            Collections.shuffle(arrived);
            arrived.sort(Comparator.comparingInt((Integer horse) -> -places[horse]));
            finish(arrived.get(0));
        }
    }

    static String track(int place) {
        int now = Math.min(GOAL, place);
        return ChatColor.GREEN + "=".repeat(now) + ChatColor.GRAY + "-".repeat(GOAL - now);
    }

    void finish(int winner) {
        race.cancel();
        race = null;
        isRunning = false;
        Bukkit.broadcastMessage(ChatColor.GOLD + HORSES.get(winner) + " wins the race!");
        List<Bet> all = List.copyOf(bets.values());
        bets.clear();
        for (Bet bet : all) {
            if (bet.horse == winner) {
                Diamonds.give(bet.player, bet.diamonds * PAYS);
                bet.player.sendMessage(ChatColor.GREEN + "You win " + bet.diamonds * PAYS + " diamonds!");
            } else {
                bet.player.sendMessage(ChatColor.RED + "Your horse lost.");
            }
        }
    }

    /** Items cannot be given to somebody who is gone, so the bet goes back before the start and is lost after it. */
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Bet bet = bets.remove(event.getPlayer().getUniqueId());
        if (bet != null && !isRunning) {
            Diamonds.give(bet.player, bet.diamonds);
        }
    }
}
