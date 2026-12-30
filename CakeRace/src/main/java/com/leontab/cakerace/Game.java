package com.leontab.cakerace;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Cake;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

class Game extends Match {

    private Location start;

    Game(JavaPlugin plugin) {
        super(plugin, "Cake Race", "cakerace", 2);
    }

    @Override
    void prepare() {
        start = sky();
        floor = start.getY() - 5;
        change(start.clone().add(-2, 0, -2), points.size() * 4 + 1, 1, 6, Material.PINK_CONCRETE);
        for (int number = 0; number < points.size(); number++) {
            change(cakeOf(number).getRelative(BlockFace.DOWN), Material.OAK_PLANKS);
            change(cakeOf(number), Material.CAKE);
        }
    }

    private Block cakeOf(int number) {
        return start.getBlock().getRelative(number * 4, 2, 2);
    }

    private int numberOf(Player player) {
        return List.copyOf(points.keySet()).indexOf(player);
    }

    @Override
    Location spawnOf(Player player) {
        return start.clone().add(numberOf(player) * 4 + 0.5, 1, 0.5);
    }

    @Override
    void equip(Player player) {
        player.sendMessage(ChatColor.LIGHT_PURPLE + "Eat as fast as you can!");
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onEat(PlayerInteractEvent event) {
        if (points.containsKey(event.getPlayer()) && event.getAction() == Action.RIGHT_CLICK_BLOCK
                && event.getHand() == EquipmentSlot.HAND) {
            eat(event.getPlayer(), event.getClickedBlock());
        }
    }

    /** Players are never hungry in the game, so the slices are taken away here. */
    void eat(Player player, Block block) {
        Block cake = cakeOf(numberOf(player));
        if (!block.equals(cake)) {
            return;
        }
        int slices = Math.max(1, Math.min(500, plugin.getConfig().getInt("slices", 21)));
        int eaten = points.merge(player, 1, Integer::sum);
        player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_EAT, 1, 1);
        if (eaten >= slices) {
            finish(List.of(player));
        } else if (cake.getBlockData() instanceof Cake data) {
            data.setBites(eaten % 7);
            cake.setBlockData(data);
        }
    }

    Block cake(Player player) {
        return cakeOf(numberOf(player));
    }
}
