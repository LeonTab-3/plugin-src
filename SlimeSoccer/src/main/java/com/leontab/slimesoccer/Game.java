package com.leontab.slimesoccer;

import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Slime;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.List;

class Game extends Match {

    private static final int LENGTH = 33; // Along x
    private static final int WIDTH = 17; // Along z

    private Location corner;
    private Slime ball;
    private final int[] goals = new int[2];

    Game(JavaPlugin plugin) {
        super(plugin, "Slime Soccer", "soccer", 2);
    }

    @Override
    void prepare() {
        goals[0] = 0;
        goals[1] = 0;
        corner = sky().add(-LENGTH / 2, 0, -WIDTH / 2);
        change(corner, LENGTH, 1, WIDTH, Material.GREEN_CONCRETE);
        change(corner.clone().add(LENGTH / 2, 0, 0), 1, 1, WIDTH, Material.WHITE_CONCRETE);
        change(corner.clone().add(0, 0, WIDTH / 2 - 2), 2, 1, 5, Material.RED_CONCRETE);
        change(corner.clone().add(LENGTH - 2, 0, WIDTH / 2 - 2), 2, 1, 5, Material.BLUE_CONCRETE);
        for (int side = 0; side < 2; side++) {
            change(corner.clone().add(side * (LENGTH + 1) - 1, 1, -1), 1, 5, WIDTH + 2, Material.GLASS);
            change(corner.clone().add(-1, 1, side * (WIDTH + 1) - 1), LENGTH + 2, 5, 1, Material.GLASS);
        }
        floor = corner.getY() - 5;
        newBall();
    }

    private void newBall() {
        if (ball != null) {
            ball.remove();
        }
        ball = keep(corner.getWorld().spawn(corner.clone().add(LENGTH / 2.0, 1.5, WIDTH / 2.0), Slime.class));
        ball.setSize(2);
        ball.setInvulnerable(false);
        ball.setCustomName(ChatColor.GREEN + "Ball");
    }

    /** 0 is red and 1 is blue. */
    int teamOf(Player player) {
        return numberOf(player) % 2;
    }

    @Override
    Location spawnOf(Player player) {
        Location place = corner.clone().add(teamOf(player) == 0 ? 6 : LENGTH - 6, 1, WIDTH / 2.0);
        place.setYaw(teamOf(player) == 0 ? -90 : 90);
        return place;
    }

    @Override
    void equip(Player player) {
        boolean isRed = teamOf(player) == 0;
        ItemStack shirt = new ItemStack(Material.LEATHER_CHESTPLATE);
        LeatherArmorMeta meta = (LeatherArmorMeta) shirt.getItemMeta();
        meta.setColor(isRed ? Color.RED : Color.BLUE);
        shirt.setItemMeta(meta);
        player.getInventory().setChestplate(shirt);
        player.sendMessage(isRed ? ChatColor.RED + "You play for red. Kick the slime into the blue goal!"
                : ChatColor.BLUE + "You play for blue. Kick the slime into the red goal!");
    }

    @EventHandler
    public void onKick(EntityDamageEvent event) {
        if (!event.getEntity().equals(ball)) {
            return;
        }
        event.setCancelled(true);
        if (event instanceof EntityDamageByEntityEvent hit && hit.getDamager() instanceof Player player
                && points.containsKey(player)) {
            Vector way = player.getLocation().getDirection().setY(0);
            ball.setVelocity((way.lengthSquared() == 0 ? new Vector(1, 0, 0) : way.normalize())
                    .multiply(player.isSprinting() ? 1.4 : 0.9).setY(0.35));
        }
    }

    /** The ball must not hurt or follow anybody. */
    @EventHandler
    public void onTarget(EntityTargetEvent event) {
        if (event.getEntity().equals(ball)) {
            event.setCancelled(true);
        }
    }

    @Override
    void tick() {
        if (ball == null || !ball.isValid() || ball.getLocation().getY() < floor) {
            newBall();
            return;
        }
        int team = goalAt(ball.getLocation());
        if (team >= 0) {
            goals[team]++;
            say(ChatColor.GOLD + "Goal for " + (team == 0 ? "red" : "blue") + "! " + goals[0] + ":" + goals[1]);
            if (goals[team] >= Math.max(1, plugin.getConfig().getInt("goals-to-win", 3))) {
                win(team);
                return;
            }
            newBall();
            points.keySet().forEach(player -> player.teleport(spawnOf(player)));
        }
    }

    /** Returns the team that gets the point, or -1. */
    int goalAt(Location place) {
        double x = place.getX() - corner.getX();
        double z = place.getZ() - corner.getZ() - WIDTH / 2.0;
        if (Math.abs(z) > 2.8) {
            return -1;
        }
        return x < 2.2 ? 1 : x > LENGTH - 2.2 ? 0 : -1;
    }

    private void win(int team) {
        finish(points.keySet().stream().filter(player -> teamOf(player) == team).toList());
    }

    @Override
    void checkLast() {
        // Without an enemy the game is over
        if (isRunning() && points.keySet().stream().mapToInt(this::teamOf).distinct().count() <= 1) {
            finish(List.copyOf(points.keySet()));
        }
    }

    @Override
    void timeUp() {
        if (goals[0] == goals[1]) {
            finish(List.of());
        } else {
            win(goals[0] > goals[1] ? 0 : 1);
        }
    }

    Slime ball() {
        return ball;
    }
}
