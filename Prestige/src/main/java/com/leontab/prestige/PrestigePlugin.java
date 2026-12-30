package com.leontab.prestige;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.UUID;

public class PrestigePlugin extends JavaPlugin implements Listener {

    private static final UUID MODIFIER = UUID.fromString("5b1f7c3e-3c0a-4d43-9a51-7a5e0c1b2d10");

    private NamespacedKey key;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "stars");
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getOnlinePlayers().forEach(this::update);
    }

    private int stars(Player player) {
        return player.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0);
    }

    private void update(Player player) {
        AttributeInstance health = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        for (AttributeModifier modifier : List.copyOf(health.getModifiers())) {
            if (modifier.getUniqueId().equals(MODIFIER)) {
                health.removeModifier(modifier);
            }
        }
        double more = stars(player) * Math.max(0, Math.min(20, getConfig().getDouble("health", 2)));
        if (more > 0) {
            health.addModifier(new AttributeModifier(MODIFIER, "prestige", more,
                    AttributeModifier.Operation.ADD_NUMBER));
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        update(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        int stars = stars(event.getPlayer());
        if (stars > 0) {
            event.setFormat(ChatColor.GOLD + "★".repeat(stars) + ChatColor.RESET + " " + event.getFormat());
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can get a star.");
            return true;
        }
        int stars = stars(player);
        int levels = Math.max(1, getConfig().getInt("levels", 50)) + stars * Math.max(0,
                getConfig().getInt("more-levels", 10));
        if (stars >= Math.max(1, Math.min(10, getConfig().getInt("max-stars", 5)))) {
            player.sendMessage(ChatColor.GOLD + "You already have all stars.");
        } else if (player.getLevel() < levels) {
            player.sendMessage(ChatColor.RED + "You need level " + levels + " for the next star.");
        } else if (args.length != 1 || !args[0].equalsIgnoreCase("confirm")) {
            player.sendMessage(ChatColor.YELLOW + "The next star takes all your levels. Use /prestige confirm.");
        } else {
            player.setLevel(0);
            player.setExp(0);
            player.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, stars + 1);
            update(player);
            getServer().broadcastMessage(ChatColor.GOLD + player.getName() + " has " + (stars + 1) + " "
                    + (stars == 0 ? "star" : "stars") + " now!");
        }
        return true;
    }
}
