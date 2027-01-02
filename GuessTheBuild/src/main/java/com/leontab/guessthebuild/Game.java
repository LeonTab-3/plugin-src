package com.leontab.guessthebuild;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

class Game extends Match {

    private static final int SIZE = 15;
    private static final List<Material> BLOCKS = List.of(Material.WHITE_WOOL, Material.BLACK_WOOL, Material.GRAY_WOOL,
            Material.RED_WOOL, Material.ORANGE_WOOL, Material.YELLOW_WOOL, Material.LIME_WOOL, Material.GREEN_WOOL,
            Material.LIGHT_BLUE_WOOL, Material.BLUE_WOOL, Material.PINK_WOOL, Material.BROWN_WOOL, Material.OAK_PLANKS,
            Material.STONE, Material.GLASS, Material.GLOWSTONE);

    private final Deque<Player> waiting = new ArrayDeque<>(); // Who still has to build
    private final Deque<String> words = new ArrayDeque<>();
    private final Set<Player> solved = ConcurrentHashMap.newKeySet();
    private volatile Player builder;
    private volatile String word = "";
    private Location start;
    private int left;
    private int time;

    Game(JavaPlugin plugin) {
        super(plugin, "Guess the Build", "guessthebuild", 2);
    }

    @Override
    void prepare() {
        start = sky();
        floor = start.getY() - 5;
        change(start, SIZE, 1, SIZE, Material.SMOOTH_STONE);
        change(start.clone().add(3, 0, 4), 9, 1, 9, Material.QUARTZ_BLOCK);
        builder = null;
        waiting.clear();
        waiting.addAll(points.keySet());
        List<String> all = new ArrayList<>(plugin.getConfig().getStringList("words"));
        Collections.shuffle(all);
        words.clear();
        words.addAll(all);
        time = Math.max(10, Math.min(600, plugin.getConfig().getInt("build-seconds", 90)));
    }

    @Override
    Location spawnOf(Player player) {
        return player.equals(builder) ? start.clone().add(SIZE / 2.0, 1, 3.5)
                : start.clone().add(1.5 + numberOf(player) * 2 % 12, 1, 1.5);
    }

    @Override
    void equip(Player player) {
        player.sendMessage(ChatColor.GOLD + "One player builds, all others guess it in the chat.");
    }

    Player builder() {
        return builder;
    }

    String word() {
        return word;
    }

    @Override
    void tick() {
        left--;
        boolean isSolved = points.keySet().stream().allMatch(player -> player.equals(builder)
                || solved.contains(player));
        if (builder != null && points.containsKey(builder) && left > 0 && !isSolved) {
            if (left == time / 2) {
                say(ChatColor.YELLOW + "It begins with " + word.substring(0, 1).toUpperCase(Locale.ROOT) + " and has "
                        + word.length() + " letters.");
            }
            return;
        }
        if (builder != null) {
            say(ChatColor.AQUA + "The word was " + word + ".");
        }
        next();
    }

    private void next() {
        builder = null;
        solved.clear();
        points.keySet().forEach(player -> player.getInventory().clear());
        Player next = waiting.poll();
        while (next != null && !points.containsKey(next)) {
            next = waiting.poll();
        }
        if (next == null || words.isEmpty()) {
            timeUp();
            return;
        }
        change(start.clone().add(3, 1, 4), 9, 9, 9, Material.AIR);
        word = words.poll().trim().toLowerCase(Locale.ROOT);
        builder = next;
        left = time;
        say(ChatColor.GREEN + next.getName() + " builds now. What is it? Write it into the chat!");
        next.sendMessage(ChatColor.GOLD + "Your word: " + word);
        next.teleport(spawnOf(next));
        for (Material type : BLOCKS) {
            next.getInventory().addItem(new ItemStack(type, 64));
        }
    }

    void guess(Player player) {
        if (builder == null || player.equals(builder) || !points.containsKey(player) || !solved.add(player)) {
            return;
        }
        points.merge(player, Math.max(1, 4 - solved.size()), Integer::sum);
        points.merge(builder, 1, Integer::sum);
        say(ChatColor.GREEN + player.getName() + " knows it!");
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 1);
    }

    /** Comes from another thread, so the rest happens in the next tick. */
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        if (builder == null || !points.containsKey(player)
                || !event.getMessage().toLowerCase(Locale.ROOT).contains(word)) {
            return;
        }
        event.setCancelled(true);
        if (player.equals(builder) || solved.contains(player)) {
            player.sendMessage(ChatColor.RED + "Do not tell it to the others!");
        } else {
            plugin.getServer().getScheduler().runTask(plugin, () -> guess(player));
        }
    }

    @Override
    boolean allowsBlock(Player player, Block block) {
        int x = block.getX() - start.getBlockX();
        int y = block.getY() - start.getBlockY();
        int z = block.getZ() - start.getBlockZ();
        return player.equals(builder) && x >= 3 && x < 12 && y >= 1 && y < 10 && z >= 4 && z < 13;
    }

    @EventHandler
    public void onHitBlock(BlockDamageEvent event) {
        if (points.containsKey(event.getPlayer()) && allowsBlock(event.getPlayer(), event.getBlock())) {
            event.setInstaBreak(true);
        }
    }
}
