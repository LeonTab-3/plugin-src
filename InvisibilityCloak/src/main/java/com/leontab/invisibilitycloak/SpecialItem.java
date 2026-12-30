package com.leontab.invisibilitycloak;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.stream.Stream;

/** An item with a special power. A hidden mark tells it apart from usual items, so a name from an anvil is no trick. */
class SpecialItem {

    private final JavaPlugin plugin;
    private final NamespacedKey key;
    private final ItemStack item;

    SpecialItem(JavaPlugin plugin, String id, Material material, String name, String... lore) {
        this.plugin = plugin;
        key = new NamespacedKey(plugin, id);
        item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.RESET + "" + ChatColor.AQUA + name);
        meta.setLore(Stream.of(lore).map(line -> ChatColor.GRAY + line).toList());
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
    }

    /** Lets players craft it. The rows look like "AB ", and every letter stands for a material. */
    SpecialItem craftedFrom(int amount, String top, String middle, String bottom, Map<Character, Material> materials) {
        ShapedRecipe recipe = new ShapedRecipe(key, create(amount)).shape(top, middle, bottom);
        materials.forEach(recipe::setIngredient);
        // It is still there after a reload of the server
        Bukkit.removeRecipe(key);
        Bukkit.addRecipe(recipe);
        return this;
    }

    ItemStack create(int amount) {
        ItemStack copy = item.clone();
        copy.setAmount(amount);
        return copy;
    }

    boolean is(ItemStack other) {
        return other != null && other.getType() == item.getType() && other.hasItemMeta()
                && other.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    /** For a command like "/jetpack [player]". */
    boolean give(CommandSender sender, String[] args) {
        if (args.length > 1) {
            return false;
        }
        Player player = args.length == 1 ? Bukkit.getPlayerExact(args[0]) : sender instanceof Player self ? self : null;
        if (player == null) {
            sender.sendMessage(ChatColor.RED + (args.length == 1 ? args[0] + " is not online." : "Name a player."));
            return true;
        }
        for (ItemStack rest : player.getInventory().addItem(create(1)).values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), rest);
        }
        sender.sendMessage(ChatColor.GREEN + player.getName() + " got it: " + item.getItemMeta().getDisplayName());
        plugin.getLogger().info(sender.getName() + " gave " + key.getKey() + " to " + player.getName());
        return true;
    }
}
