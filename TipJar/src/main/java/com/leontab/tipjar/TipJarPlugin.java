package com.leontab.tipjar;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public class TipJarPlugin extends JavaPlugin implements Listener {

    private DataFile data; // "jars.<world x y z>": the owner, "money.<uuid>": diamonds

    @Override
    public void onEnable() {
        data = new DataFile(this, "jars.yml");
        getServer().getPluginManager().registerEvents(this, this);
    }

    private static String path(Block block) {
        return "jars." + block.getWorld().getUID() + "_" + block.getX() + "_" + block.getY() + "_" + block.getZ();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can have a tip jar.");
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("collect")) {
            String path = "money." + player.getUniqueId();
            int money = data.yaml.getInt(path);
            data.yaml.set(path, null);
            data.save();
            Diamonds.give(player, money);
            player.sendMessage(money == 0 ? ChatColor.YELLOW + "Your jars are empty."
                    : ChatColor.GREEN + "You got " + money + " diamonds.");
        } else if (args.length == 0) {
            place(player, player.getTargetBlockExact(5));
        } else {
            return false;
        }
        return true;
    }

    void place(Player player, Block block) {
        if (block == null || block.getType() != Material.FLOWER_POT) {
            player.sendMessage(ChatColor.RED + "Look at an empty flower pot.");
        } else if (data.yaml.contains(path(block))) {
            player.sendMessage(ChatColor.RED + "This already is a tip jar.");
        } else {
            data.yaml.set(path(block), player.getUniqueId().toString());
            data.save();
            player.sendMessage(ChatColor.GREEN + "This is your tip jar now. Get the diamonds with /tipjar collect.");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        String owner = data.yaml.getString(path(event.getClickedBlock()));
        if (owner == null || event.getClickedBlock().getType() != Material.FLOWER_POT) {
            return; // An explosion may have taken the jar away
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        String name = Bukkit.getOfflinePlayer(UUID.fromString(owner)).getName();
        if (owner.equals(player.getUniqueId().toString())) {
            player.sendMessage(ChatColor.YELLOW + "There are " + data.yaml.getInt("money." + owner)
                    + " diamonds for you: /tipjar collect");
        } else if (player.getInventory().getItemInMainHand().getType() != Material.DIAMOND) {
            player.sendMessage(ChatColor.YELLOW + "This is the tip jar of " + name + ". Click it with a diamond.");
        } else if (Diamonds.take(player, 1)) {
            data.yaml.set("money." + owner, data.yaml.getInt("money." + owner) + 1);
            data.save();
            player.sendMessage(ChatColor.GREEN + "You gave " + name + " a diamond.");
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);
            Player other = Bukkit.getPlayer(UUID.fromString(owner));
            if (other != null) {
                other.sendMessage(ChatColor.GREEN + player.getName() + " put a diamond into your tip jar.");
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (data.yaml.contains(path(event.getBlock()))) {
            data.yaml.set(path(event.getBlock()), null);
            data.save();
        }
    }
}
