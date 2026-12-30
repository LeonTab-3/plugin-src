package com.leontab.domination;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

class Game extends Match {

    private static final int LENGTH = 41;
    private static final int WIDTH = 21;

    private Location corner;
    private final int[] owners = new int[3]; // -1 is nobody
    private final int[] teamPoints = new int[2];
    private final Map<UUID, Integer> teams = new HashMap<>();

    Game(JavaPlugin plugin) {
        super(plugin, "Domination", "domination", 2);
    }

    @Override
    void prepare() {
        corner = sky().add(-LENGTH / 2, 0, -WIDTH / 2);
        floor = corner.getY() - 5;
        Arrays.fill(owners, -1);
        Arrays.fill(teamPoints, 0);
        teams.clear();
        int number = 0;
        for (Player player : points.keySet()) {
            teams.put(player.getUniqueId(), number++ % 2);
        }
        change(corner, LENGTH, 1, WIDTH, Material.STONE_BRICKS);
        for (int side = 0; side < 2; side++) {
            change(corner.clone().add(side * (LENGTH + 1) - 1, 1, -1), 1, 4, WIDTH + 2, Material.GLASS);
            change(corner.clone().add(-1, 1, side * (WIDTH + 1) - 1), LENGTH + 2, 4, 1, Material.GLASS);
        }
        for (int zone = 0; zone < 3; zone++) {
            change(zone(zone).getRelative(-2, 0, -2).getLocation(), 5, 1, 5, Material.WHITE_CONCRETE);
        }
        // Walls between the places
        for (int x : new int[]{15, 25}) {
            change(corner.clone().add(x, 1, 7), 1, 3, 7, Material.STONE_BRICKS);
        }
    }

    /** The block in the middle of a place, on the floor. */
    Block zone(int zone) {
        return corner.getBlock().getRelative(10 + zone * 10, 0, zone == 1 ? WIDTH / 2 : 4 + zone * 6);
    }

    int teamOf(Player player) {
        return teams.getOrDefault(player.getUniqueId(), 0);
    }

    @Override
    Location spawnOf(Player player) {
        Location place = corner.clone().add(teamOf(player) == 0 ? 2.5 : LENGTH - 2.5, 1, WIDTH / 2.0);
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
        player.getInventory().addItem(new ItemStack(Material.STONE_SWORD), new ItemStack(Material.BOW),
                new ItemStack(Material.ARROW, 16));
        player.sendMessage(ChatColor.GOLD + "You are " + (isRed ? "red" : "blue") + ". Hold the three places!");
    }

    @Override
    boolean allowsDamage(Player victim, Player attacker, EntityDamageEvent event) {
        return attacker == null || teamOf(victim) != teamOf(attacker);
    }

    @Override
    void tick() {
        for (int zone = 0; zone < 3; zone++) {
            boolean[] isThere = new boolean[2];
            Block middle = zone(zone);
            for (Player player : points.keySet()) {
                Block feet = player.getLocation().getBlock();
                if (Math.abs(feet.getX() - middle.getX()) <= 2 && Math.abs(feet.getZ() - middle.getZ()) <= 2
                        && !player.isDead()) {
                    isThere[teamOf(player)] = true;
                }
            }
            int team = isThere[0] ? 0 : 1;
            if (isThere[0] != isThere[1] && owners[zone] != team) {
                owners[zone] = team;
                change(middle, team == 0 ? Material.RED_CONCRETE : Material.BLUE_CONCRETE);
                say((team == 0 ? ChatColor.RED + "Red" : ChatColor.BLUE + "Blue") + " took place " + (zone + 1) + ".");
            }
            if (owners[zone] >= 0) {
                teamPoints[owners[zone]]++;
            }
        }
        int goal = Math.max(1, plugin.getConfig().getInt("points-to-win", 200));
        String text = ChatColor.RED + "" + teamPoints[0] + ChatColor.GRAY + " : " + ChatColor.BLUE + teamPoints[1];
        for (Player player : points.keySet()) {
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(text));
        }
        if (Math.max(teamPoints[0], teamPoints[1]) >= goal) {
            timeUp();
        }
    }

    @Override
    void checkLast() {
        if (isRunning() && points.keySet().stream().mapToInt(this::teamOf).distinct().count() <= 1) {
            finish(List.copyOf(points.keySet()));
        }
    }

    @Override
    void timeUp() {
        int best = teamPoints[0] > teamPoints[1] ? 0 : 1;
        finish(teamPoints[0] == teamPoints[1] ? List.of()
                : points.keySet().stream().filter(player -> teamOf(player) == best).toList());
    }
}
