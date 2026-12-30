package com.leontab.towerofhanoi;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

class Tower extends Menu {

    static final int DISCS = 5;
    private static final Material[] COLORS = {Material.RED_WOOL, Material.ORANGE_WOOL, Material.YELLOW_WOOL,
            Material.LIME_WOOL, Material.BLUE_WOOL};

    private final List<Deque<Integer>> pegs = List.of(new ArrayDeque<>(), new ArrayDeque<>(), new ArrayDeque<>());
    private final Record record;
    private int chosen = -1;
    private int moves;

    Tower(Record record) {
        super(6, "Move the tower to the right");
        this.record = record;
        for (int disc = DISCS; disc >= 1; disc--) {
            pegs.get(0).push(disc);
        }
        draw();
    }

    private void draw() {
        getInventory().clear();
        for (int peg = 0; peg < 3; peg++) {
            int column = 1 + peg * 3;
            set(45 + column, peg == chosen ? Material.LIME_CONCRETE : Material.OAK_PLANKS, "Peg " + (peg + 1));
            int row = DISCS - pegs.get(peg).size();
            for (int disc : pegs.get(peg)) {
                set(row * 9 + column, COLORS[disc - 1], "Disc " + disc);
                ItemStack item = getInventory().getItem(row * 9 + column);
                item.setAmount(disc);
                getInventory().setItem(row * 9 + column, item);
                row++;
            }
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        int peg = slot % 9 / 3;
        if (pegs.get(2).size() == DISCS) {
            return;
        }
        if (chosen < 0) {
            chosen = pegs.get(peg).isEmpty() ? -1 : peg;
        } else {
            Deque<Integer> from = pegs.get(chosen);
            Deque<Integer> to = pegs.get(peg);
            if (peg != chosen && (to.isEmpty() || to.peek() > from.peek())) {
                to.push(from.pop());
                moves++;
            }
            chosen = -1;
        }
        draw();
        if (pegs.get(2).size() == DISCS) {
            player.sendMessage(ChatColor.GREEN + "Done with " + moves + " moves! The best way needs 31.");
            record.add(player, moves);
        }
    }
}
