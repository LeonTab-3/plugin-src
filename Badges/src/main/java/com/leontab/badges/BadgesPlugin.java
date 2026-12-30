package com.leontab.badges;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.Statistic;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class BadgesPlugin extends JavaPlugin implements Listener {

    enum Badge {
        MINER("⛏", Material.DIAMOND, "Miner", "Mine a diamond ore"),
        HUNTER("⚔", Material.IRON_SWORD, "Hunter", "Kill 100 monsters"),
        DRAGON("♛", Material.DRAGON_EGG, "Dragon slayer", "Kill the ender dragon"),
        ANGLER("♆", Material.FISHING_ROD, "Angler", "Catch 50 fish"),
        BUILDER("⌂", Material.BRICKS, "Builder", "Place 5000 blocks"),
        RUNNER("➳", Material.LEATHER_BOOTS, "Runner", "Walk 50 kilometers"),
        UNLUCKY("☠", Material.SKELETON_SKULL, "Unlucky", "Die 50 times"),
        OLD("★", Material.CLOCK, "Old friend", "Play for 48 hours");

        final String symbol;
        final Material icon;
        final String title;
        final String task;

        Badge(String symbol, Material icon, String title, String task) {
            this.symbol = symbol;
            this.icon = icon;
            this.title = title;
            this.task = task;
        }
    }

    private NamespacedKey shownKey;
    private NamespacedKey ownedKey;
    private NamespacedKey placedKey;

    @Override
    public void onEnable() {
        shownKey = new NamespacedKey(this, "shown");
        ownedKey = new NamespacedKey(this, "owned"); // One bit for every badge
        placedKey = new NamespacedKey(this, "placed");
        Menu.register(this);
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::checkStatistics),
                600, 600);
    }

    boolean has(Player player, Badge badge) {
        return (player.getPersistentDataContainer().getOrDefault(ownedKey, PersistentDataType.INTEGER, 0)
                & 1 << badge.ordinal()) != 0;
    }

    void award(Player player, Badge badge) {
        if (!has(player, badge)) {
            int owned = player.getPersistentDataContainer().getOrDefault(ownedKey, PersistentDataType.INTEGER, 0);
            player.getPersistentDataContainer().set(ownedKey, PersistentDataType.INTEGER, owned | 1 << badge.ordinal());
            player.sendMessage(ChatColor.GOLD + "New badge " + badge.symbol + " " + badge.title
                    + "! Wear it with /badges.");
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 1);
        }
    }

    private void checkStatistics(Player player) {
        Map<Badge, Boolean> reached = Map.of(
                Badge.HUNTER, player.getStatistic(Statistic.MOB_KILLS) >= 100,
                Badge.ANGLER, player.getStatistic(Statistic.FISH_CAUGHT) >= 50,
                Badge.UNLUCKY, player.getStatistic(Statistic.DEATHS) >= 50,
                Badge.OLD, player.getStatistic(Statistic.PLAY_ONE_MINUTE) >= 48 * 72_000,
                Badge.RUNNER, (long) player.getStatistic(Statistic.WALK_ONE_CM)
                        + player.getStatistic(Statistic.SPRINT_ONE_CM) >= 5_000_000);
        reached.forEach((badge, isReached) -> {
            if (isReached) {
                award(player, badge);
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (event.getBlock().getType().name().endsWith("DIAMOND_ORE")) {
            award(event.getPlayer(), Badge.MINER);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        int placed = player.getPersistentDataContainer().getOrDefault(placedKey, PersistentDataType.INTEGER, 0) + 1;
        player.getPersistentDataContainer().set(placedKey, PersistentDataType.INTEGER, placed);
        if (placed >= 5000) {
            award(player, Badge.BUILDER);
        }
    }

    @EventHandler
    public void onKill(EntityDeathEvent event) {
        if (event.getEntityType() == EntityType.ENDER_DRAGON && event.getEntity().getKiller() != null) {
            award(event.getEntity().getKiller(), Badge.DRAGON);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        String name = event.getPlayer().getPersistentDataContainer().get(shownKey, PersistentDataType.STRING);
        if (name != null) {
            event.setFormat(ChatColor.GOLD + Badge.valueOf(name).symbol + ChatColor.RESET + " " + event.getFormat());
        }
    }

    private static class Overview extends Menu {

        private final BadgesPlugin plugin;

        private Overview(BadgesPlugin plugin, Player player) {
            super(1, "Your badges");
            this.plugin = plugin;
            for (Badge badge : Badge.values()) {
                boolean owned = plugin.has(player, badge);
                set(badge.ordinal(), owned ? badge.icon : Material.GRAY_DYE, badge.symbol + " " + badge.title,
                        ChatColor.GRAY + badge.task, owned ? ChatColor.GREEN + "Click to wear it"
                        : ChatColor.RED + "Not yet");
            }
            set(8, Material.BARRIER, "Wear no badge");
        }

        @Override
        void click(Player player, int slot, boolean isRight) {
            if (slot == 8) {
                player.getPersistentDataContainer().remove(plugin.shownKey);
                player.closeInventory();
            } else if (slot < Badge.values().length && plugin.has(player, Badge.values()[slot])) {
                player.getPersistentDataContainer().set(plugin.shownKey, PersistentDataType.STRING,
                        Badge.values()[slot].name());
                player.closeInventory();
                player.sendMessage(ChatColor.GREEN + "You wear " + Badge.values()[slot].symbol + " now.");
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            new Overview(this, player).open(player);
        } else {
            sender.sendMessage("Only players can play.");
        }
        return true;
    }
}
