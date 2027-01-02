package com.leontab.autographs;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class AutographsPlugin extends JavaPlugin implements Listener {

    private static final int MOST = 5;

    private final Map<UUID, UUID> asked = new HashMap<>(); // The star and the fan
    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "signed");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can sign something.");
            return true;
        }
        if (args.length != 1) {
            return false;
        }
        if (args[0].equalsIgnoreCase("accept")) {
            UUID fan = asked.remove(player.getUniqueId());
            Player other = fan == null ? null : Bukkit.getPlayer(fan);
            if (other == null) {
                player.sendMessage(ChatColor.RED + "Nobody has asked you.");
            } else {
                sign(player, other);
            }
            return true;
        }
        Player star = Bukkit.getPlayerExact(args[0]);
        if (star == null || !player.canSee(star) || star.equals(player)) {
            player.sendMessage(ChatColor.RED + "Ask another player who is online.");
        } else if (player.getInventory().getItemInMainHand().getType().isAir()) {
            player.sendMessage(ChatColor.RED + "Hold the item for the autograph.");
        } else {
            asked.put(star.getUniqueId(), player.getUniqueId());
            player.sendMessage(ChatColor.YELLOW + "You asked " + star.getName() + ". Keep the item in your hand.");
            star.sendMessage(ChatColor.GOLD + player.getName() + " wants your autograph: /autograph accept");
        }
        return true;
    }

    private void sign(Player star, Player fan) {
        ItemStack item = fan.getInventory().getItemInMainHand();
        ItemMeta meta = item.getType().isAir() ? null : item.getItemMeta();
        String signed = meta == null ? "" : meta.getPersistentDataContainer().getOrDefault(key,
                PersistentDataType.STRING, "");
        if (meta == null) {
            star.sendMessage(ChatColor.RED + fan.getName() + " holds nothing.");
        } else if (signed.contains(star.getUniqueId().toString()) || signed.split(";").length >= MOST) {
            star.sendMessage(ChatColor.RED + "There is no room for your name.");
        } else {
            meta.getPersistentDataContainer().set(key, PersistentDataType.STRING,
                    signed.isEmpty() ? star.getUniqueId().toString() : signed + ";" + star.getUniqueId());
            List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
            lore.add(ChatColor.GOLD + "" + ChatColor.ITALIC + "Signed by " + star.getName() + ", " + LocalDate.now());
            meta.setLore(lore);
            item.setItemMeta(meta);
            fan.getInventory().setItemInMainHand(item);
            star.sendMessage(ChatColor.GREEN + "You signed it.");
            fan.sendMessage(ChatColor.GREEN + star.getName() + " signed your item!");
            fan.playSound(fan.getLocation(), Sound.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1, 1);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        asked.remove(event.getPlayer().getUniqueId());
    }
}
