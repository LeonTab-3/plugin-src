package com.leontab.backpack;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.UUID;
import java.util.logging.Level;

public class BackpackPlugin extends JavaPlugin implements Listener {

    private static final int MAX_SIZE = 54;

    private int size;

    private static class BackpackHolder implements InventoryHolder {
        private final UUID owner;
        private Inventory inventory;

        BackpackHolder(UUID owner) {
            this.owner = owner;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        size = Math.max(1, Math.min(6, getConfig().getInt("rows", 3))) * 9;
        getServer().getPluginManager().registerEvents(this, this);
    }

    // The server stops this plugin before it closes the inventories, so save them here
    @Override
    public void onDisable() {
        for (Player player : new ArrayList<>(Bukkit.getOnlinePlayers())) {
            if (player.getOpenInventory().getTopInventory() != null
                    && player.getOpenInventory().getTopInventory().getHolder() instanceof BackpackHolder holder) {
                save(holder);
                player.closeInventory();
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have a backpack.");
            return true;
        }
        // Closing first saves a backpack that is still open. Otherwise its items would exist twice.
        player.closeInventory();
        try {
            player.openInventory(load(player.getUniqueId()));
        } catch (IOException | InvalidConfigurationException e) {
            // Opening an empty backpack now would delete everything in the broken file
            getLogger().log(Level.SEVERE, "Could not read the backpack of " + player.getName(), e);
            player.sendMessage("Your backpack could not be opened. Please tell an admin.");
        }
        return true;
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof BackpackHolder holder) {
            save(holder);
        }
    }

    private File fileOf(UUID owner) {
        return new File(new File(getDataFolder(), "backpacks"), owner + ".yml");
    }

    private Inventory load(UUID owner) throws IOException, InvalidConfigurationException {
        YamlConfiguration data = new YamlConfiguration();
        if (fileOf(owner).exists()) {
            data.load(fileOf(owner));
        }
        // When the config.yml gets fewer rows, a backpack stays as large as its items need
        int neededSize = size;
        for (String slot : data.getKeys(false)) {
            neededSize = Math.max(neededSize, (Integer.parseInt(slot) / 9 + 1) * 9);
        }

        BackpackHolder holder = new BackpackHolder(owner);
        holder.inventory = Bukkit.createInventory(holder, Math.min(neededSize, MAX_SIZE), "Backpack");
        for (String slot : data.getKeys(false)) {
            holder.inventory.setItem(Integer.parseInt(slot), data.getItemStack(slot));
        }
        return holder.inventory;
    }

    private void save(BackpackHolder holder) {
        YamlConfiguration data = new YamlConfiguration();
        for (int slot = 0; slot < holder.inventory.getSize(); slot++) {
            ItemStack item = holder.inventory.getItem(slot);
            if (item != null && !item.getType().isAir()) {
                data.set(String.valueOf(slot), item);
            }
        }
        try {
            data.save(fileOf(holder.owner));
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save the backpack of " + holder.owner, e);
        }
    }
}
