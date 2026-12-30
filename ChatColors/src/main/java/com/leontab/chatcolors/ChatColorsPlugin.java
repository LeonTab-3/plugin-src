package com.leontab.chatcolors;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public class ChatColorsPlugin extends JavaPlugin implements Listener {

    static final List<ChatColor> COLORS = Stream.of(ChatColor.values()).filter(ChatColor::isColor)
            .filter(color -> color != ChatColor.BLACK).toList();
    private static final List<Material> WOOL = List.of(Material.BLUE_WOOL, Material.GREEN_WOOL, Material.CYAN_WOOL,
            Material.RED_WOOL, Material.PURPLE_WOOL, Material.ORANGE_WOOL, Material.LIGHT_GRAY_WOOL,
            Material.GRAY_WOOL, Material.BLUE_CONCRETE, Material.LIME_WOOL, Material.LIGHT_BLUE_WOOL,
            Material.RED_CONCRETE, Material.PINK_WOOL, Material.YELLOW_WOOL, Material.WHITE_WOOL);

    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "color");
        Menu.register(this);
        getServer().getPluginManager().registerEvents(this, this);
    }

    private static class Colors extends Menu {

        private final NamespacedKey key;

        private Colors(NamespacedKey key) {
            super(2, "Your chat color");
            this.key = key;
            for (int i = 0; i < COLORS.size(); i++) {
                set(i, WOOL.get(i), COLORS.get(i) + COLORS.get(i).name().toLowerCase(Locale.ROOT).replace('_', ' '));
            }
        }

        @Override
        void click(Player player, int slot, boolean isRight) {
            if (slot < COLORS.size()) {
                ChatColor color = COLORS.get(slot);
                player.getPersistentDataContainer().set(key, PersistentDataType.STRING, color.name());
                player.closeInventory();
                player.sendMessage(color + "You write in this color now.");
            }
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        String name = event.getPlayer().getPersistentDataContainer().get(key, PersistentDataType.STRING);
        if (name != null) {
            event.setMessage(ChatColor.valueOf(name) + event.getMessage());
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            new Colors(key).open(player);
        } else {
            sender.sendMessage("Only players can play.");
        }
        return true;
    }
}
