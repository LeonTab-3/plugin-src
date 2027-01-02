package com.leontab.splegg;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Egg;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerEggThrowEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;


class Game extends Match {

    private static final Material FLOOR = Material.TERRACOTTA;

    private Location arena;
    private int players; // At the start, so the places stay the same when somebody leaves

    Game(JavaPlugin plugin) {
        super(plugin, "Splegg", "splegg", 2);
    }

    @Override
    void prepare() {
        players = points.size();
        arena = sky();
        int radius = Math.max(4, Math.min(30, plugin.getConfig().getInt("radius", 12)));
        change(arena.clone().add(-radius, 0, -radius), radius * 2 + 1, 1, radius * 2 + 1, FLOOR);
        floor = arena.getY() - 6;
    }

    @Override
    Location spawnOf(Player player) {
        double angle = Math.PI * 2 * numberOf(player) / Math.max(1, players);
        return arena.clone().add(0.5 + Math.cos(angle) * 3, 1, 0.5 + Math.sin(angle) * 3);
    }

    @Override
    void equip(Player player) {
        player.getInventory().setItem(0, Items.named(Material.IRON_SHOVEL, ChatColor.YELLOW + "Egg gun",
                ChatColor.GRAY + "Hold right-click to shoot"));
        player.getInventory().setHeldItemSlot(0);
    }

    @EventHandler
    public void onShoot(PlayerInteractEvent event) {
        if (points.containsKey(event.getPlayer()) && event.getAction().name().startsWith("RIGHT_CLICK")
                && event.getHand() == EquipmentSlot.HAND) {
            event.getPlayer().launchProjectile(Egg.class,
                    event.getPlayer().getLocation().getDirection().multiply(1.6));
        }
    }

    @EventHandler
    public void onEgg(PlayerEggThrowEvent event) {
        if (points.containsKey(event.getPlayer())) {
            event.setHatching(false);
        }
    }

    @EventHandler
    public void onLand(ProjectileHitEvent event) {
        if (event.getEntity().getShooter() instanceof Player player && points.containsKey(player)
                && event.getHitBlock() != null) {
            destroy(event.getHitBlock());
        }
    }

    void destroy(Block block) {
        if (block.getType() == FLOOR && block.getY() == arena.getBlockY()) {
            block.setType(Material.AIR);
        }
    }

    @Override
    void fell(Player player) {
        out(player, player.getName() + " fell down.");
    }
}
