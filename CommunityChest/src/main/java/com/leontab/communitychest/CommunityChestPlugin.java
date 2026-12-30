package com.leontab.communitychest;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.List;

public class CommunityChestPlugin extends JavaPlugin implements Listener {

    private DataFile data;
    private Inventory chest;

    @Override
    public void onEnable() {
        data = new DataFile(this, "chest.yml");
        chest = getServer().createInventory(null, 54, "Community chest");
        List<?> items = data.yaml.getList("items", List.of());
        for (int slot = 0; slot < Math.min(chest.getSize(), items.size()); slot++) {
            chest.setItem(slot, (ItemStack) items.get(slot));
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        if (chest != null) {
            save();
            // An open menu would lose everything that is done from now on
            List.copyOf(chest.getViewers()).forEach(HumanEntity::closeInventory);
        }
    }

    private void save() {
        data.yaml.set("items", Arrays.asList(chest.getContents()));
        data.save();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            player.openInventory(chest);
        } else {
            sender.sendMessage("Only players can open it.");
        }
        return true;
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getInventory().equals(chest)) {
            save();
            getLogger().info(event.getPlayer().getName() + " looked into the community chest.");
        }
    }
}
