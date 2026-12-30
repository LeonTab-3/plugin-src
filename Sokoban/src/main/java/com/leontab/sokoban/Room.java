package com.leontab.sokoban;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

class Room extends Menu {

    static final int WIDTH = 9;
    static final int HEIGHT = 6;
    private static final int[] WAYS = {1, -1, WIDTH, -WIDTH};

    final boolean[] walls = new boolean[WIDTH * HEIGHT];
    final Set<Integer> goals = new HashSet<>();
    final Set<Integer> boxes = new HashSet<>();
    int player;
    private final Record record;
    private int moves;

    Room(Record record) {
        super(HEIGHT, "Push the boxes");
        this.record = record;
        do {
            build();
        } while (isSolved());
        draw();
    }

    /** Begins with the solution and pulls the boxes away, so there is always a way back. */
    private void build() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        goals.clear();
        boxes.clear();
        for (int field = 0; field < walls.length; field++) {
            boolean isEdge = field % WIDTH == 0 || field % WIDTH == WIDTH - 1 || field < WIDTH
                    || field >= walls.length - WIDTH;
            walls[field] = isEdge || random.nextInt(10) == 0;
        }
        while (goals.size() < 3) {
            goals.add(freeField(random));
        }
        boxes.addAll(goals);
        do {
            player = freeField(random);
        } while (boxes.contains(player));
        for (int i = 0; i < 400; i++) {
            int way = WAYS[random.nextInt(WAYS.length)];
            int next = player + way;
            if (walls[next] || boxes.contains(next)) {
                continue;
            }
            if (boxes.remove(player - way)) {
                boxes.add(player);
            }
            player = next;
        }
    }

    private int freeField(ThreadLocalRandom random) {
        int field;
        do {
            field = random.nextInt(walls.length);
        } while (walls[field]);
        return field;
    }

    boolean isSolved() {
        return boxes.equals(goals);
    }

    private void draw() {
        for (int field = 0; field < walls.length; field++) {
            if (walls[field]) {
                set(field, Material.BRICKS, "Wall");
            } else if (field == player) {
                set(field, Material.PLAYER_HEAD, "You");
            } else if (boxes.contains(field)) {
                set(field, goals.contains(field) ? Material.EMERALD_BLOCK : Material.CHEST, "Box");
            } else if (goals.contains(field)) {
                set(field, Material.LIME_STAINED_GLASS_PANE, "A box belongs here");
            } else {
                getInventory().setItem(field, null);
            }
        }
    }

    @Override
    void click(Player who, int slot, boolean isRight) {
        int way;
        if (slot == player || isSolved()) {
            return;
        } else if (slot / WIDTH == player / WIDTH) {
            way = slot > player ? 1 : -1;
        } else if (slot % WIDTH == player % WIDTH) {
            way = slot > player ? WIDTH : -WIDTH;
        } else {
            return;
        }
        int next = player + way;
        if (walls[next] || boxes.contains(next) && (walls[next + way] || boxes.contains(next + way))) {
            return;
        }
        if (boxes.remove(next)) {
            boxes.add(next + way);
        }
        player = next;
        moves++;
        draw();
        if (isSolved()) {
            who.sendMessage(ChatColor.GREEN + "Solved with " + moves + " steps!");
            record.add(who, moves);
        }
    }
}
