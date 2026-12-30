package com.leontab.whackamole;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.concurrent.ThreadLocalRandom;

class Garden extends Menu {

    private static final int GAME_TICKS = 600;

    int mole = -1;
    private final Record record;
    private final BukkitTask task;
    private int ticks;
    private int nextMove;
    private int points;

    Garden(JavaPlugin plugin, Player player, Record record) {
        super(3, "Hit the moles!");
        this.record = record;
        for (int slot = 0; slot < 27; slot++) {
            set(slot, Material.DIRT, " ");
        }
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> tick(player), 1, 1);
    }

    private void tick(Player player) {
        ticks++;
        if (ticks > GAME_TICKS) {
            task.cancel();
            hide();
            player.sendMessage(ChatColor.GREEN + "Time is up! You hit " + points + " moles.");
            if (points > 0) {
                record.add(player, points);
            }
        } else if (ticks >= nextMove) {
            hide();
            mole = ThreadLocalRandom.current().nextInt(27);
            set(mole, Material.BROWN_WOOL, "Mole");
            // They get faster until the end
            nextMove = ticks + 25 - 15 * ticks / GAME_TICKS;
        }
    }

    private void hide() {
        if (mole >= 0) {
            set(mole, Material.DIRT, " ");
            mole = -1;
        }
    }

    @Override
    void click(Player player, int slot, boolean isRight) {
        if (slot == mole) {
            points++;
            hide();
            nextMove = ticks + 5;
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_STRONG, 1, 1);
        } else if (points > 0 && ticks <= GAME_TICKS) {
            // Clicking everywhere does not help
            points--;
        }
    }

    @Override
    void close(Player player) {
        task.cancel();
    }
}
