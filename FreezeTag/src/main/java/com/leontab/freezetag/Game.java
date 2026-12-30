package com.leontab.freezetag;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

class Game extends Match {

    final Set<UUID> catchers = new HashSet<>();
    final Set<UUID> frozen = new HashSet<>();

    Game(JavaPlugin plugin) {
        super(plugin, "Freeze Tag", "freezetag", 2);
    }

    @Override
    void prepare() {
        catchers.clear();
        frozen.clear();
        List<Player> players = new ArrayList<>(points.keySet());
        Collections.shuffle(players);
        players.subList(0, Math.max(1, players.size() / 4)).forEach(player -> catchers.add(player.getUniqueId()));
    }

    @Override
    void equip(Player player) {
        boolean catches = catchers.contains(player.getUniqueId());
        player.getInventory().setHelmet(new ItemStack(catches ? Material.RED_WOOL : Material.LIGHT_BLUE_WOOL));
        player.sendMessage(catches ? ChatColor.RED + "You are a catcher. Hit the others to freeze them!"
                : ChatColor.AQUA + "Run away! Hit frozen friends to free them.");
        if (catches) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100_000, 0));
        }
    }

    @Override
    boolean allowsDamage(Player victim, Player attacker, EntityDamageEvent event) {
        if (attacker != null) {
            touch(attacker, victim);
        }
        return false;
    }

    void touch(Player attacker, Player victim) {
        UUID id = victim.getUniqueId();
        if (frozen.contains(attacker.getUniqueId()) || catchers.contains(id)) {
            return;
        }
        if (catchers.contains(attacker.getUniqueId())) {
            if (frozen.add(id)) {
                victim.getInventory().setHelmet(new ItemStack(Material.ICE));
                say(ChatColor.AQUA + attacker.getName() + " froze " + victim.getName() + ".");
                points.merge(attacker, 1, Integer::sum);
                plugin.getServer().getScheduler().runTask(plugin, this::checkFrozen);
            }
        } else if (frozen.remove(id)) {
            victim.getInventory().setHelmet(new ItemStack(Material.LIGHT_BLUE_WOOL));
            say(ChatColor.GREEN + attacker.getName() + " freed " + victim.getName() + ".");
        }
    }

    private List<Player> team(boolean catching) {
        return points.keySet().stream().filter(player -> catchers.contains(player.getUniqueId()) == catching).toList();
    }

    private void checkFrozen() {
        if (isRunning() && team(false).stream().allMatch(player -> frozen.contains(player.getUniqueId()))) {
            finish(team(true));
        }
    }

    @Override
    void checkLast() {
        if (team(true).isEmpty()) {
            finish(team(false));
        } else {
            checkFrozen();
        }
    }

    @Override
    void timeUp() {
        finish(team(false));
    }

    @EventHandler(ignoreCancelled = true)
    public void onWalk(PlayerMoveEvent event) {
        if (event.getTo() != null && points.containsKey(event.getPlayer())
                && frozen.contains(event.getPlayer().getUniqueId())
                && (event.getFrom().getX() != event.getTo().getX() || event.getFrom().getZ() != event.getTo().getZ())) {
            event.setCancelled(true);
        }
    }
}
