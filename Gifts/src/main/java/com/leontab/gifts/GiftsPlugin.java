package com.leontab.gifts;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;

public class GiftsPlugin extends JavaPlugin implements Listener {

    private NamespacedKey forKey;
    private NamespacedKey itemKey;

    @Override
    public void onEnable() {
        forKey = new NamespacedKey(this, "for");
        itemKey = new NamespacedKey(this, "item");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can make presents.");
            return true;
        }
        if (args.length == 0) {
            return false;
        }
        Player other = Bukkit.getPlayerExact(args[0]);
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (other == null || !player.canSee(other)) {
            player.sendMessage(ChatColor.RED + args[0] + " is not online.");
        } else if (hand.getType().isAir()) {
            player.sendMessage(ChatColor.RED + "Hold the item that you want to wrap.");
        } else if (hand.hasItemMeta() && hand.getItemMeta().getPersistentDataContainer().has(itemKey,
                PersistentDataType.STRING)) {
            player.sendMessage(ChatColor.RED + "This is already a present.");
        } else {
            YamlConfiguration yaml = new YamlConfiguration();
            yaml.set("item", hand);
            String text = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
            ItemStack gift = Items.named(Material.RED_SHULKER_BOX, ChatColor.RED + "Present for " + other.getName(),
                    ChatColor.GRAY + "From " + player.getName(), ChatColor.WHITE + text);
            ItemMeta meta = gift.getItemMeta();
            meta.getPersistentDataContainer().set(forKey, PersistentDataType.STRING, other.getUniqueId().toString());
            meta.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, yaml.saveToString());
            gift.setItemMeta(meta);
            player.getInventory().setItemInMainHand(gift);
            player.sendMessage(ChatColor.GREEN + "Wrapped! Give it to " + other.getName() + ".");
        }
        return true;
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        // Somebody could have dyed the box, so the color says nothing
        if (item == null || !item.hasItemMeta()) {
            return;
        }
        PersistentDataContainer saved = item.getItemMeta().getPersistentDataContainer();
        String owner = saved.get(forKey, PersistentDataType.STRING);
        String content = saved.get(itemKey, PersistentDataType.STRING);
        if (owner == null || content == null) {
            return;
        }
        event.setCancelled(true); // It must never become a real box
        Player player = event.getPlayer();
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (!owner.equals(player.getUniqueId().toString())) {
            player.sendMessage(ChatColor.RED + "This present is not for you.");
            return;
        }
        YamlConfiguration yaml = new YamlConfiguration();
        try {
            yaml.loadFromString(content);
        } catch (InvalidConfigurationException e) {
            getLogger().warning("Could not open a present: " + e.getMessage());
        }
        ItemStack inside = yaml.getItemStack("item");
        if (inside == null) {
            player.sendMessage(ChatColor.RED + "This present is damaged.");
            return;
        }
        player.getInventory().setItem(event.getHand(), null);
        Items.give(player, inside);
        player.sendMessage(ChatColor.GREEN + "You open the present!");
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1, 1.5f);
    }

    @EventHandler
    public void onDispense(BlockDispenseEvent event) {
        ItemStack item = event.getItem();
        if (item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(itemKey,
                PersistentDataType.STRING)) {
            event.setCancelled(true);
        }
    }
}
