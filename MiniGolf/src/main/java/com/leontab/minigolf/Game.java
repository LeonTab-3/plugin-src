package com.leontab.minigolf;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

class Game extends Match {

    static final int WIDTH = 9;
    static final int LENGTH = 25;
    private static final int MOST_STROKES = 10;

    /** One ball. The place is relative to the corner of its course. */
    static class Ball {

        double x = WIDTH / 2.0;
        double z = 2.5;
        double speedX;
        double speedZ;
        int hole;
        int strokes; // For this hole
        ArmorStand stand;
    }

    private Location start;
    private final List<boolean[][]> courses = new ArrayList<>();
    private final Map<UUID, Ball> balls = new HashMap<>();
    private final Map<UUID, Long> sneaking = new HashMap<>();
    private BukkitTask task;

    Game(JavaPlugin plugin) {
        super(plugin, "Mini Golf", "minigolf", 2);
    }

    private int holes() {
        return Math.max(1, Math.min(9, plugin.getConfig().getInt("holes", 3)));
    }

    /** True is a wall. Every wall leaves a gap of three blocks. */
    static boolean[][] course(Random random) {
        boolean[][] walls = new boolean[WIDTH][LENGTH];
        for (int z = 6; z < LENGTH - 5; z += 5) {
            int gap = random.nextInt(WIDTH - 2);
            for (int x = 0; x < WIDTH; x++) {
                walls[x][z] = x < gap || x > gap + 2;
            }
        }
        return walls;
    }

    @Override
    void prepare() {
        start = sky();
        floor = start.getY() - 5;
        courses.clear();
        balls.clear();
        sneaking.clear();
        for (int hole = 0; hole < holes(); hole++) {
            boolean[][] walls = course(new Random());
            courses.add(walls);
            Location corner = corner(hole);
            change(corner.clone().add(-1, 0, -1), WIDTH + 2, 1, LENGTH + 2, Material.GREEN_CONCRETE);
            for (int side = 0; side < 2; side++) {
                change(corner.clone().add(side * (WIDTH + 1) - 1, 1, -1), 1, 1, LENGTH + 2, Material.OAK_PLANKS);
                change(corner.clone().add(-1, 1, side * (LENGTH + 1) - 1), WIDTH + 2, 1, 1, Material.OAK_PLANKS);
            }
            for (int x = 0; x < WIDTH; x++) {
                for (int z = 0; z < LENGTH; z++) {
                    if (walls[x][z]) {
                        change(corner.clone().add(x, 1, z).getBlock(), Material.OAK_PLANKS);
                    }
                }
            }
            change(corner.clone().add(WIDTH / 2, 0, LENGTH - 3).getBlock(), Material.BLACK_CONCRETE);
        }
        if (task != null) {
            task.cancel();
        }
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::roll, 1, 1);
    }

    private Location corner(int hole) {
        return start.clone().add(hole * (WIDTH + 4), 0, 0);
    }

    @Override
    Location spawnOf(Player player) {
        Ball ball = balls.get(player.getUniqueId());
        return corner(ball == null ? 0 : Math.min(ball.hole, holes() - 1)).add(WIDTH / 2.0, 1, 1);
    }

    @Override
    void equip(Player player) {
        player.getInventory().setItem(0, Items.named(Material.GOLDEN_HOE, "Club", "Hold sneak for more power"));
        player.sendMessage(ChatColor.GREEN + "Left-click to hit your ball. The hole is black.");
        Ball ball = balls.computeIfAbsent(player.getUniqueId(), id -> new Ball());
        if (ball.stand == null) {
            ball.stand = keep(start.getWorld().spawn(place(ball), ArmorStand.class));
            ball.stand.setInvulnerable(true);
            ball.stand.setGravity(false);
            ball.stand.setVisible(false);
            ball.stand.setSmall(true);
            ball.stand.setCustomName(player.getName());
            ball.stand.setCustomNameVisible(true);
            ball.stand.getEquipment().setHelmet(new ItemStack(Material.SNOW_BLOCK));
        }
    }

    private Location place(Ball ball) {
        // Only the head of the armor stand looks like a ball
        return corner(ball.hole).add(ball.x, 0.3, ball.z);
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        if (points.containsKey(event.getPlayer())) {
            if (event.isSneaking()) {
                sneaking.put(event.getPlayer().getUniqueId(), System.currentTimeMillis());
            } else {
                sneaking.remove(event.getPlayer().getUniqueId());
            }
        }
    }

    @EventHandler
    public void onSwing(PlayerAnimationEvent event) {
        Player player = event.getPlayer();
        if (!points.containsKey(player) || player.getInventory().getHeldItemSlot() != 0) {
            return;
        }
        Long since = sneaking.get(player.getUniqueId());
        double held = since == null ? 0 : (System.currentTimeMillis() - since) / 1000.0;
        if (since != null) {
            sneaking.put(player.getUniqueId(), System.currentTimeMillis());
        }
        stroke(player, player.getLocation().getDirection(), 0.15 + Math.min(3, held) * 0.25);
    }

    void stroke(Player player, Vector look, double power) {
        Ball ball = balls.get(player.getUniqueId());
        Vector way = look.clone().setY(0);
        if (ball == null || ball.speedX != 0 || ball.speedZ != 0 || way.lengthSquared() == 0) {
            return; // It still rolls
        }
        way.normalize().multiply(power);
        ball.speedX = way.getX();
        ball.speedZ = way.getZ();
        ball.strokes++;
        player.playSound(player.getLocation(), Sound.BLOCK_WOOD_HIT, 1, 1.6f);
    }

    /** Moves the ball for one tick. Returns true if it falls into the hole. */
    static boolean move(Ball ball, boolean[][] walls) {
        // Small steps, so a fast ball goes through no wall
        for (int step = 0; step < 4; step++) {
            double x = ball.x + ball.speedX / 4;
            if (isWall(walls, x, ball.z)) {
                ball.speedX = -ball.speedX;
            } else {
                ball.x = x;
            }
            double z = ball.z + ball.speedZ / 4;
            if (isWall(walls, ball.x, z)) {
                ball.speedZ = -ball.speedZ;
            } else {
                ball.z = z;
            }
            double speed = Math.hypot(ball.speedX, ball.speedZ);
            if (Math.hypot(ball.x - WIDTH / 2.0, ball.z - (LENGTH - 2.5)) < 0.6 && speed < 0.6) {
                return true;
            }
        }
        ball.speedX *= 0.97;
        ball.speedZ *= 0.97;
        if (Math.hypot(ball.speedX, ball.speedZ) < 0.015) {
            ball.speedX = 0;
            ball.speedZ = 0;
        }
        return false;
    }

    private static boolean isWall(boolean[][] walls, double x, double z) {
        return x < 0 || z < 0 || x >= WIDTH || z >= LENGTH || walls[(int) x][(int) z];
    }

    private void roll() {
        if (!isRunning()) {
            task.cancel();
            return;
        }
        for (Player player : List.copyOf(points.keySet())) {
            Ball ball = balls.get(player.getUniqueId());
            if (ball == null || ball.hole >= holes() || ball.speedX == 0 && ball.speedZ == 0) {
                continue;
            }
            boolean isIn = move(ball, courses.get(ball.hole));
            boolean isTooMuch = ball.strokes >= MOST_STROKES && ball.speedX == 0 && ball.speedZ == 0;
            if (isIn || isTooMuch) {
                done(player, ball, isIn);
            }
            if (!isRunning()) {
                return;
            }
            if (ball.hole < holes()) {
                ball.stand.teleport(place(ball));
            }
        }
    }

    private void done(Player player, Ball ball, boolean isIn) {
        // Fewer strokes are better, so the points count down
        points.merge(player, 100 - ball.strokes - (isIn ? 0 : 2), Integer::sum);
        say(ChatColor.YELLOW + player.getName() + (isIn ? " needed " + ball.strokes + (ball.strokes == 1 ? " stroke"
                : " strokes") : " gave up") + " at hole " + (ball.hole + 1) + ".");
        ball.hole++;
        ball.strokes = 0;
        ball.speedX = 0;
        ball.speedZ = 0;
        ball.x = WIDTH / 2.0;
        ball.z = 2.5;
        if (ball.hole < holes()) {
            player.teleport(spawnOf(player));
        } else if (!areAllDone()) {
            player.sendMessage(ChatColor.GREEN + "You are done. Wait for the others.");
        } else {
            timeUp();
        }
    }

    private boolean areAllDone() {
        return points.keySet().stream().allMatch(player -> balls.get(player.getUniqueId()).hole >= holes());
    }

    @Override
    void checkLast() {
        super.checkLast();
        // Maybe the others only waited for the one who left
        if (isRunning() && areAllDone()) {
            timeUp();
        }
    }
}
