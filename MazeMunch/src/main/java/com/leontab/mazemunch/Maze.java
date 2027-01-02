package com.leontab.mazemunch;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

class Maze extends Menu {

    private static final int WIDTH = 9;
    private static final String WALLS = "........." + ".##.#.##." + "........." + ".#.###.#." + "........."
            + "...###...";
    private static final int[] WAYS = {-WIDTH, 1, WIDTH, -1};
    static final int START = 22;

    final boolean[] dots = new boolean[WALLS.length()];
    final int[] ghosts = {0, 8};
    private final int[] lastGhosts = {0, 8};
    int place = START;
    int way = -1; // One of the WAYS, or -1 for standing still
    int wanted = -1;
    int eaten;
    int round = 1;
    boolean finished;
    private final Record record;
    private final BukkitTask task;
    private Player player;
    private int ticks;

    Maze(JavaPlugin plugin, Record record) {
        super(WALLS.length() / WIDTH, "Maze munch");
        this.record = record;
        fill();
        draw();
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 20, 1);
    }

    @Override
    void open(Player who) {
        player = who;
        super.open(who);
    }

    private void fill() {
        for (int slot = 0; slot < dots.length; slot++) {
            dots[slot] = WALLS.charAt(slot) == '.' && slot != place;
        }
    }

    /** Returns the next field in this direction, or -1 at a wall. */
    static int next(int slot, int direction) {
        int next = slot + WAYS[direction];
        boolean isInside = next >= 0 && next < WALLS.length()
                && (direction % 2 == 0 || next / WIDTH == slot / WIDTH);
        return isInside && WALLS.charAt(next) == '.' ? next : -1;
    }

    private void tick() {
        if (++ticks >= Math.max(3, 9 - round)) {
            ticks = 0;
            step();
        }
    }

    void step() {
        if (wanted >= 0 && next(place, wanted) >= 0) {
            way = wanted;
        }
        int next = way < 0 ? -1 : next(place, way);
        if (next >= 0) {
            place = next;
        }
        if (dots[place]) {
            dots[place] = false;
            eaten++;
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 0.5f, 1.5f);
        }
        if (!isCaught()) {
            moveGhosts();
            isCaught();
        }
        if (!finished && IntStream.range(0, dots.length).noneMatch(slot -> dots[slot])) {
            round++;
            fill();
            player.sendMessage(ChatColor.GREEN + "Round " + round + "!");
        }
        draw();
    }

    private static int distance(int one, int two) {
        return Math.abs(one % WIDTH - two % WIDTH) + Math.abs(one / WIDTH - two / WIDTH);
    }

    /** Most of the time a ghost takes the best way, but it never turns around. */
    private void moveGhosts() {
        for (int ghost = 0; ghost < ghosts.length; ghost++) {
            int now = ghosts[ghost];
            int last = lastGhosts[ghost];
            List<Integer> ways = new ArrayList<>(IntStream.range(0, WAYS.length).map(direction -> next(now, direction))
                    .filter(slot -> slot >= 0 && slot != last).boxed().toList());
            Collections.shuffle(ways);
            if (ThreadLocalRandom.current().nextInt(10) < 6) {
                ways.sort(Comparator.comparingInt(slot -> distance(slot, place)));
            }
            lastGhosts[ghost] = now;
            ghosts[ghost] = ways.isEmpty() ? last : ways.get(0);
        }
    }

    private boolean isCaught() {
        if (!finished && IntStream.of(ghosts).anyMatch(ghost -> ghost == place)) {
            finished = true;
            task.cancel();
            player.sendMessage(ChatColor.RED + "Caught! " + ChatColor.YELLOW + "You ate " + eaten + " dots.");
            if (eaten > 0) {
                record.add(player, eaten);
            }
        }
        return finished;
    }

    private void draw() {
        for (int slot = 0; slot < dots.length; slot++) {
            if (WALLS.charAt(slot) != '.') {
                set(slot, Material.BLUE_STAINED_GLASS_PANE, "Wall");
            } else if (dots[slot]) {
                set(slot, Material.GOLD_NUGGET, "Dot");
            } else {
                getInventory().setItem(slot, null);
            }
        }
        set(place, finished ? Material.REDSTONE : Material.YELLOW_WOOL, "Dots: " + eaten);
        for (int ghost : ghosts) {
            set(ghost, Material.GHAST_SPAWN_EGG, "Ghost");
        }
    }

    @Override
    void click(Player who, int slot, boolean isRight) {
        int x = slot % WIDTH - place % WIDTH;
        int y = slot / WIDTH - place / WIDTH;
        if (x != 0 && Math.abs(x) >= Math.abs(y)) {
            wanted = x > 0 ? 1 : 3;
        } else if (y != 0) {
            wanted = y > 0 ? 2 : 0;
        }
    }

    @Override
    void close(Player who) {
        finished = true;
        task.cancel();
    }
}
