package com.leontab.piggybank;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class PiggyBankPlugin extends JavaPlugin implements Listener {

    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "diamonds");
        NamespacedKey name = new NamespacedKey(this, "piggybank");
        ShapedRecipe recipe = new ShapedRecipe(name, create(0)).shape("WWW", "W W", "WGW")
                .setIngredient('W', Material.PINK_WOOL).setIngredient('G', Material.GOLD_INGOT);
        getServer().removeRecipe(name);
        getServer().addRecipe(recipe);
        getServer().getPluginManager().registerEvents(this, this);
    }

    private ItemStack create(int diamonds) {
        ItemStack pig = Items.named(Material.PIG_SPAWN_EGG, ChatColor.LIGHT_PURPLE + "Piggy bank",
                ChatColor.GRAY + "" + diamonds + " diamonds", ChatColor.GRAY + "Break it with /piggybank smash");
        ItemMeta meta = pig.getItemMeta();
        meta.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, diamonds);
        pig.setItemMeta(meta);
        return pig;
    }

    /** The diamonds inside, or -1 if this is no piggy bank. */
    private int count(ItemStack item) {
        return item == null || item.getType() != Material.PIG_SPAWN_EGG || !item.hasItemMeta() ? -1
                : item.getItemMeta().getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, -1);
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        int inside = count(event.getItem());
        if (inside < 0) {
            return;
        }
        // Never lets a real pig out
        event.setCancelled(true);
        Player player = event.getPlayer();
        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (event.getItem().getAmount() > 1) {
                player.sendMessage(ChatColor.RED + "Hold only one piggy bank.");
            } else if (Diamonds.take(player, 1)) {
                player.getInventory().setItem(event.getHand(), create(inside + 1));
                player.playSound(player.getLocation(), Sound.ENTITY_PIG_AMBIENT, 1, 1.5f);
            }
        }
    }

    @EventHandler
    public void onClickEntity(PlayerInteractEntityEvent event) {
        // A spawn egg on a pig would make a small one
        if (count(event.getPlayer().getInventory().getItem(event.getHand())) >= 0) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDispense(BlockDispenseEvent event) {
        if (count(event.getItem()) >= 0) {
            event.setCancelled(true);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("smash") && sender instanceof Player player) {
            smash(player);
            return true;
        }
        if (!sender.hasPermission("piggybank.give")) {
            sender.sendMessage(ChatColor.YELLOW + "Hold a piggy bank and use /piggybank smash.");
            return true;
        }
        Player player = args.length == 1 ? Bukkit.getPlayerExact(args[0]) : sender instanceof Player self ? self : null;
        if (player == null) {
            sender.sendMessage(ChatColor.RED + "Name a player who is online.");
        } else {
            Items.give(player, create(0));
            sender.sendMessage(ChatColor.GREEN + player.getName() + " got a piggy bank.");
        }
        return true;
    }

    private void smash(Player player) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        int inside = count(hand);
        if (inside < 0) {
            player.sendMessage(ChatColor.RED + "Hold a piggy bank.");
            return;
        }
        int all = inside * hand.getAmount();
        player.getInventory().setItemInMainHand(null);
        Diamonds.give(player, all);
        player.playSound(player.getLocation(), Sound.BLOCK_GLASS_BREAK, 1, 1);
        player.sendMessage(ChatColor.GREEN + "Crash! " + all + " diamonds fall out.");
    }
}
