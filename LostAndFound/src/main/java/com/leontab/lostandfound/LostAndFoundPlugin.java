package com.leontab.lostandfound;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemDespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class LostAndFoundPlugin extends JavaPlugin implements Listener {

    static final int SIZE = 54;

    private DataFile data;
    final List<ItemStack> items = new ArrayList<>(); // The oldest one is first

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "items.yml");
        for (Object item : data.yaml.getList("items", List.of())) {
            items.add((ItemStack) item);
        }
        Menu.register(this);
        getServer().getPluginManager().registerEvents(this, this);
    }

    void save() {
        data.yaml.set("items", items);
        data.save();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDespawn(ItemDespawnEvent event) {
        ItemStack item = event.getEntity().getItemStack();
        if (!getConfig().getStringList("ignored").contains(item.getType().name())) {
            items.add(item.clone());
            while (items.size() > SIZE) {
                items.remove(0);
            }
            save();
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            new Box(this).open(player);
        } else {
            sender.sendMessage(items.size() + " items are in the box.");
        }
        return true;
    }
}
