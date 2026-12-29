package com.leontab.toolsaver;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class ToolSaverPlugin extends JavaPlugin implements Listener {

    private static final int LAST_USES = 2; // Some actions cost two uses

    private NamespacedKey offKey; // On players who do not want this
    private boolean onlyEnchanted;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        onlyEnchanted = getConfig().getBoolean("only-enchanted", true);
        offKey = new NamespacedKey(this, "off");
        getServer().getPluginManager().registerEvents(this, this);
    }

    boolean isOn(Player player) {
        return !player.getPersistentDataContainer().has(offKey, PersistentDataType.BYTE);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (args.length > 0) {
            return false;
        }
        if (isOn(player)) {
            player.getPersistentDataContainer().set(offKey, PersistentDataType.BYTE, (byte) 1);
            player.sendMessage(ChatColor.YELLOW + "Your tools can break again.");
        } else {
            player.getPersistentDataContainer().remove(offKey);
            player.sendMessage(ChatColor.GREEN + "Your tools are saved now.");
        }
        return true;
    }

    // Early, so that other plugins see that nothing happens
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (mustStop(event.getPlayer())) {
            event.setCancelled(true);
            warn(event.getPlayer());
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK
                && event.getDamager() instanceof Player player && mustStop(player)) {
            event.setCancelled(true);
            warn(player);
        }
    }

    private boolean mustStop(Player player) {
        return player.getGameMode() != GameMode.CREATIVE && isOn(player)
                && isWorn(player.getInventory().getItemInMainHand());
    }

    private boolean isWorn(ItemStack item) {
        int most = item.getType().getMaxDurability();
        if (most <= 0 || !(item.getItemMeta() instanceof Damageable meta) || meta.isUnbreakable()
                || onlyEnchanted && !meta.hasEnchants()) {
            return false;
        }
        int left = most - meta.getDamage();
        return left >= 0 && left <= LAST_USES; // Below 0 it is a special item that lasts longer
    }

    private static void warn(Player player) {
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(ChatColor.RED
                + "This tool is almost broken! Repair it, or use /toolsaver to use it up."));
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1, 1);
    }
}
