package com.leontab.smartspyglass;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

/** Something that every player turns on or off. The choice is saved together with the player. */
class Toggle {

    private final NamespacedKey key;
    private final boolean normal;

    Toggle(JavaPlugin plugin, boolean normal) {
        key = new NamespacedKey(plugin, "on");
        this.normal = normal;
    }

    boolean isOn(Player player) {
        Byte saved = player.getPersistentDataContainer().get(key, PersistentDataType.BYTE);
        return saved == null ? normal : saved == 1;
    }

    /** For a command that turns it on or off. The name is shown to the player. */
    boolean run(CommandSender sender, String name) {
        if (sender instanceof Player player) {
            boolean on = !isOn(player);
            player.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) (on ? 1 : 0));
            player.sendMessage(on ? ChatColor.GREEN + name + " is on." : ChatColor.YELLOW + name + " is off.");
        } else {
            sender.sendMessage("Only players can use this.");
        }
        return true;
    }
}
