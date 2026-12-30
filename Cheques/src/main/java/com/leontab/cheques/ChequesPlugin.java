package com.leontab.cheques;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public class ChequesPlugin extends JavaPlugin implements Listener {

    private DataFile data; // "open.<number>": diamonds of all cheques that nobody has cashed in yet
    private NamespacedKey key;

    @Override
    public void onEnable() {
        data = new DataFile(this, "cheques.yml");
        key = new NamespacedKey(this, "number");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can write a cheque.");
            return true;
        }
        if (args.length != 1 || !args[0].matches("[1-9][0-9]{0,3}")) {
            return false;
        }
        int amount = Integer.parseInt(args[0]);
        if (Diamonds.take(player, amount)) {
            String number = UUID.randomUUID().toString();
            data.yaml.set("open." + number, amount);
            data.save();
            ItemStack paper = Items.named(Material.PAPER, ChatColor.AQUA + "Cheque: " + amount + " diamonds",
                    ChatColor.GRAY + "Signed by " + player.getName(), ChatColor.GRAY + "Right-click to cash it in");
            ItemMeta meta = paper.getItemMeta();
            meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, number);
            paper.setItemMeta(meta);
            Items.give(player, paper);
            player.sendMessage(ChatColor.GREEN + "Here is your cheque.");
        }
        return true;
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        boolean isRightClick = event.getAction() == Action.RIGHT_CLICK_AIR
                || event.getAction() == Action.RIGHT_CLICK_BLOCK;
        if (!isRightClick || item == null || item.getType() != Material.PAPER || !item.hasItemMeta()) {
            return;
        }
        String number = item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (number == null) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        int amount = data.yaml.getInt("open." + number);
        player.getInventory().setItem(event.getHand(), null);
        if (amount <= 0) {
            player.sendMessage(ChatColor.RED + "Somebody already cashed this cheque in.");
            return;
        }
        data.yaml.set("open." + number, null);
        data.save();
        Diamonds.give(player, amount);
        player.sendMessage(ChatColor.GREEN + "You got " + amount + " diamonds.");
    }
}
