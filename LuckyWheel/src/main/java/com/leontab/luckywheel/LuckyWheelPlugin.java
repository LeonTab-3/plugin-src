package com.leontab.luckywheel;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LuckyWheelPlugin extends JavaPlugin {

    private final List<ItemStack> prizes = new ArrayList<>();
    private NamespacedKey dayKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        dayKey = new NamespacedKey(this, "day");
        for (String text : getConfig().getStringList("prizes")) {
            ItemStack item = Items.parse(this, text);
            if (item != null) {
                prizes.add(item);
            }
        }
        Menu.register(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can turn the wheel.");
            return true;
        }
        long today = LocalDate.now().toEpochDay();
        if (prizes.isEmpty()) {
            player.sendMessage(ChatColor.RED + "There are no prizes in the config.yml.");
        } else if (player.getPersistentDataContainer().getOrDefault(dayKey, PersistentDataType.LONG, 0L) == today) {
            player.sendMessage(ChatColor.RED + "You already turned it today. Come back tomorrow.");
        } else {
            player.getPersistentDataContainer().set(dayKey, PersistentDataType.LONG, today);
            new Wheel(this, player, prizes).open(player);
        }
        return true;
    }
}
