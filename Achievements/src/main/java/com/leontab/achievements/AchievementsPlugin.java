package com.leontab.achievements;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;

public class AchievementsPlugin extends JavaPlugin implements Listener {

    enum Goal {
        MINED(Material.STONE_PICKAXE), PLACED(Material.BRICKS), MONSTERS(Material.ZOMBIE_HEAD), EATEN(Material.BREAD),
        FISH(Material.FISHING_ROD), CRAFTED(Material.CRAFTING_TABLE);

        final Material icon;

        Goal(Material icon) {
            this.icon = icon;
        }

        String path() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Menu.register(this);
        getServer().getPluginManager().registerEvents(this, this);
    }

    int count(Player player, Goal goal) {
        return player.getPersistentDataContainer().getOrDefault(new NamespacedKey(this, goal.path()),
                PersistentDataType.INTEGER, 0);
    }

    List<Integer> levels(Goal goal) {
        return getConfig().getIntegerList("goals." + goal.path());
    }

    private void add(Player player, Goal goal, int amount) {
        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }
        int before = count(player, goal);
        int now = before + amount;
        player.getPersistentDataContainer().set(new NamespacedKey(this, goal.path()), PersistentDataType.INTEGER, now);
        List<Integer> levels = levels(goal);
        List<Integer> prizes = getConfig().getIntegerList("diamonds");
        for (int level = 0; level < levels.size(); level++) {
            if (before < levels.get(level) && now >= levels.get(level)) {
                int prize = level < prizes.size() ? Math.max(0, prizes.get(level)) : 0;
                Diamonds.give(player, prize);
                getServer().broadcastMessage(ChatColor.GOLD + player.getName() + " reached " + goal.path() + " level "
                        + (level + 1) + "!");
                player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1, 1);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        add(event.getPlayer(), Goal.MINED, 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        add(event.getPlayer(), Goal.PLACED, 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEat(PlayerItemConsumeEvent event) {
        if (event.getItem().getType().isEdible()) {
            add(event.getPlayer(), Goal.EATEN, 1);
        }
    }

    @EventHandler
    public void onKill(EntityDeathEvent event) {
        if (event.getEntity() instanceof Enemy && event.getEntity().getKiller() != null) {
            add(event.getEntity().getKiller(), Goal.MONSTERS, 1);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH) {
            add(event.getPlayer(), Goal.FISH, 1);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCraft(CraftItemEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            add(player, Goal.CRAFTED, 1);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            new Overview(this, player).open(player);
        } else {
            sender.sendMessage("Only players have achievements.");
        }
        return true;
    }
}
