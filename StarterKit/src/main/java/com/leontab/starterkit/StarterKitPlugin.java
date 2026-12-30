package com.leontab.starterkit;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.stream.Stream;

public class StarterKitPlugin extends JavaPlugin implements Listener {

    private DataFile data; // "items"

    @Override
    public void onEnable() {
        data = new DataFile(this, "kit.yml");
        if (!data.yaml.contains("items")) {
            data.yaml.set("items", List.of(new ItemStack(Material.STONE_SWORD), new ItemStack(Material.STONE_PICKAXE),
                    new ItemStack(Material.STONE_AXE), new ItemStack(Material.BREAD, 16),
                    new ItemStack(Material.TORCH, 16)));
            data.save();
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    private int give(Player player) {
        int count = 0;
        for (Object item : data.yaml.getList("items", List.of())) {
            Items.give(player, (ItemStack) item);
            count++;
        }
        return count;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (!event.getPlayer().hasPlayedBefore()) {
            give(event.getPlayer());
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have an inventory.");
            return true;
        }
        if (args.length != 1) {
            return false;
        }
        if (args[0].equalsIgnoreCase("test")) {
            player.sendMessage(ChatColor.GREEN + "New players get these " + give(player) + " stacks.");
            return true;
        }
        if (!args[0].equalsIgnoreCase("save")) {
            return false;
        }
        List<ItemStack> items = Stream.of(player.getInventory().getContents())
                .filter(item -> item != null && !item.getType().isAir()).map(ItemStack::clone).toList();
        if (items.isEmpty()) {
            player.sendMessage(ChatColor.RED + "Your inventory is empty.");
        } else {
            data.yaml.set("items", items);
            data.save();
            player.sendMessage(ChatColor.GREEN + "New players get these " + items.size() + " stacks from now on.");
        }
        return true;
    }
}
