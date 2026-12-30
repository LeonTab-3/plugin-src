package com.leontab.quizshow;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

class Game extends Match {

    record Question(String text, List<String> answers, int right) {
    }

    private static final List<Material> FIELDS = List.of(Material.RED_CONCRETE, Material.YELLOW_CONCRETE,
            Material.BLUE_CONCRETE);
    private static final List<ChatColor> COLORS = List.of(ChatColor.RED, ChatColor.YELLOW, ChatColor.BLUE);

    private Location start;
    private final Deque<String> left = new ArrayDeque<>();
    private Question question;
    private int clock;

    Game(JavaPlugin plugin) {
        super(plugin, "Quiz Show", "quizshow", 2);
    }

    static Question parse(String line, Random random) {
        String[] parts = line.split("\\|");
        if (parts.length != 4) {
            return null;
        }
        List<String> answers = new ArrayList<>(List.of(parts[1].trim(), parts[2].trim(), parts[3].trim()));
        String right = answers.get(0);
        Collections.shuffle(answers, random);
        return new Question(parts[0].trim(), answers, answers.indexOf(right));
    }

    @Override
    void prepare() {
        start = sky();
        floor = start.getY() - 5;
        question = null;
        clock = 3;
        left.clear();
        List<String> lines = new ArrayList<>(plugin.getConfig().getStringList("questions"));
        Collections.shuffle(lines);
        left.addAll(lines);
        build();
        for (int side = 0; side < 2; side++) {
            change(start.clone().add(-1, 1, side * 8 - 1), 23, 3, 1, Material.GLASS);
            change(start.clone().add(side * 22 - 1, 1, -1), 1, 3, 9, Material.GLASS);
        }
    }

    private void build() {
        for (int field = 0; field < 3; field++) {
            change(start.clone().add(field * 7, 0, 0), 7, 1, 7, FIELDS.get(field));
        }
    }

    @Override
    Location spawnOf(Player player) {
        int number = Math.max(0, List.copyOf(points.keySet()).indexOf(player));
        return start.clone().add(1.5 + number * 2 % 18, 1, 3.5);
    }

    @Override
    void equip(Player player) {
        player.sendMessage(ChatColor.GOLD + "Listen to the question and run to the right field!");
    }

    @Override
    void tick() {
        if (--clock > 0) {
            return;
        }
        if (question == null) {
            ask();
        } else {
            solve();
        }
    }

    private void ask() {
        build();
        while (question == null && !left.isEmpty()) {
            question = parse(left.removeFirst(), new Random());
        }
        if (question == null) {
            finish(List.copyOf(points.keySet())); // Nobody made a mistake until the end
            return;
        }
        clock = Math.max(3, Math.min(60, plugin.getConfig().getInt("seconds-to-think", 10)));
        say(ChatColor.GOLD + question.text);
        for (int i = 0; i < 3; i++) {
            say(COLORS.get(i) + question.answers.get(i));
        }
    }

    int fieldOf(Player player) {
        return (int) Math.max(0, Math.min(2, Math.floor((player.getLocation().getX() - start.getX()) / 7)));
    }

    void solve() {
        Question solved = question;
        question = null;
        clock = 4;
        say(ChatColor.GREEN + "Right is: " + solved.answers.get(solved.right));
        List<Player> wrong = points.keySet().stream().filter(player -> fieldOf(player) != solved.right).toList();
        if (wrong.size() == points.size()) {
            say(ChatColor.YELLOW + "Nobody knew it. The question does not count.");
            return;
        }
        for (int field = 0; field < 3; field++) {
            if (field != solved.right) {
                change(start.clone().add(field * 7, 0, 0), 7, 1, 7, Material.AIR);
            }
        }
        // Falling looks nicer, but this is safe for everybody who flies or holds on to something
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> wrong.forEach(this::fell), 30);
    }

    @Override
    void fell(Player player) {
        out(player, player.getName() + " did not know it.");
    }

    Question question() {
        return question;
    }
}
