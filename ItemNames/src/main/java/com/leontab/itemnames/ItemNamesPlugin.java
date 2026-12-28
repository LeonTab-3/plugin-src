package com.leontab.itemnames;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class ItemNamesPlugin extends JavaPlugin {

    private NamespacedKey ownKey; // Marks descriptions from this plugin
    private int levels;
    private int maxLength;
    private int maxLines;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        ownKey = new NamespacedKey(this, "lore");
        levels = Math.max(0, getConfig().getInt("levels", 1));
        maxLength = Math.max(1, getConfig().getInt("max-length", 40));
        maxLines = Math.max(1, getConfig().getInt("max-lines", 4));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can name items.");
            return true;
        }
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType().isAir()) {
            player.sendMessage(ChatColor.RED + "Hold an item in your hand.");
            return true;
        }
        ItemMeta meta = item.getItemMeta();
        // Kits, wands and other special items explain themselves with their name and description
        if (isSpecial(meta)) {
            player.sendMessage(ChatColor.RED + "This is a special item. It cannot be changed.");
            return true;
        }
        String text = String.join(" ", args).trim();
        List<String> lines = new ArrayList<>();
        // A name is only one line
        for (String line : command.getName().equals("rename") ? new String[]{text} : text.split("\\|", -1)) {
            lines.add(color(player, line.trim()));
        }
        if (!text.isEmpty() && !isAllowed(player, lines)) {
            return true;
        }
        if (command.getName().equals("rename")) {
            meta.setDisplayName(text.isEmpty() ? null : lines.get(0));
        } else {
            meta.setLore(text.isEmpty() ? null : lines);
            if (text.isEmpty()) {
                meta.getPersistentDataContainer().remove(ownKey);
            } else {
                meta.getPersistentDataContainer().set(ownKey, PersistentDataType.BYTE, (byte) 1);
            }
        }
        if (!text.isEmpty() && player.getGameMode() != GameMode.CREATIVE) {
            player.setLevel(player.getLevel() - levels);
        }
        item.setItemMeta(meta);
        player.getInventory().setItemInMainHand(item);
        player.sendMessage(ChatColor.GREEN + "Your item was changed.");
        return true;
    }

    /** Items of other plugins carry hidden data or a description that is not from here. */
    private boolean isSpecial(ItemMeta meta) {
        boolean own = meta.getPersistentDataContainer().has(ownKey, PersistentDataType.BYTE);
        return meta.getPersistentDataContainer().getKeys().size() > (own ? 1 : 0) || meta.hasLore() && !own;
    }

    private static String color(Player player, String line) {
        return player.hasPermission("itemnames.color") ? ChatColor.translateAlternateColorCodes('&', line) : line;
    }

    private boolean isAllowed(Player player, List<String> lines) {
        if (lines.size() > maxLines) {
            player.sendMessage(ChatColor.RED + "You can use " + maxLines + " lines.");
        } else if (lines.stream().anyMatch(line -> ChatColor.stripColor(line).length() > maxLength)) {
            player.sendMessage(ChatColor.RED + "You can use " + maxLength + " letters per line.");
        } else if (lines.stream().allMatch(line -> ChatColor.stripColor(line).isBlank())) {
            player.sendMessage(ChatColor.RED + "There has to be some text.");
        } else if (player.getLevel() < levels && player.getGameMode() != GameMode.CREATIVE) {
            player.sendMessage(ChatColor.RED + "You need " + levels + " experience "
                    + (levels == 1 ? "level." : "levels."));
        } else {
            return true;
        }
        return false;
    }
}
