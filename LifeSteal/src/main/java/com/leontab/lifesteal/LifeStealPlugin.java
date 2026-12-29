package com.leontab.lifesteal;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class LifeStealPlugin extends JavaPlugin implements Listener {

    private NamespacedKey heartsKey;
    private NamespacedKey heartItemKey;
    private int startHearts;
    private int minHearts;
    private int maxHearts;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        minHearts = Math.max(1, getConfig().getInt("min-hearts", 1));
        maxHearts = Math.max(minHearts, getConfig().getInt("max-hearts", 20));
        startHearts = Math.min(maxHearts, Math.max(minHearts, getConfig().getInt("start-hearts", 10)));
        heartsKey = new NamespacedKey(this, "hearts");
        heartItemKey = new NamespacedKey(this, "heart-item");

        getServer().getPluginManager().registerEvents(this, this);
        getServer().getOnlinePlayers().forEach(this::applyHearts);
    }

    int getHearts(Player player) {
        return player.getPersistentDataContainer().getOrDefault(heartsKey, PersistentDataType.INTEGER, startHearts);
    }

    void setHearts(Player player, int hearts) {
        player.getPersistentDataContainer().set(heartsKey, PersistentDataType.INTEGER, hearts);
        applyHearts(player);
    }

    private void applyHearts(Player player) {
        AttributeInstance maxHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }
        maxHealth.setBaseValue(getHearts(player) * 2);
        if (player.getHealth() > maxHealth.getValue()) {
            player.setHealth(maxHealth.getValue());
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        applyHearts(event.getPlayer());
    }

    // One tick later, because the server resets the player during the respawn
    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        getServer().getScheduler().runTask(this, () -> {
            applyHearts(player);
            player.setHealth(player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
        });
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim)) {
            return;
        }

        int victimHearts = getHearts(victim);
        if (victimHearts <= minHearts) {
            killer.sendMessage(ChatColor.GRAY + victim.getName() + " has no heart left to steal.");
            return;
        }
        setHearts(victim, victimHearts - 1);
        victim.sendMessage(ChatColor.RED + killer.getName() + " stole one of your hearts. You have "
                + (victimHearts - 1) + " left.");

        int killerHearts = getHearts(killer);
        if (killerHearts < maxHearts) {
            setHearts(killer, killerHearts + 1);
            killer.sendMessage(ChatColor.GREEN + "You stole a heart from " + victim.getName() + ". You now have "
                    + (killerHearts + 1) + ".");
        } else {
            // The stolen heart is not lost, the killer can trade or keep it
            giveHeartItem(killer);
            killer.sendMessage(ChatColor.GREEN + "You already have " + maxHearts
                    + " hearts, so you got the heart as an item.");
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have hearts.");
            return true;
        }
        int hearts = getHearts(player);
        if (hearts <= minHearts || player.isDead()) {
            player.sendMessage(ChatColor.RED + "You have no heart to spare.");
            return true;
        }
        setHearts(player, hearts - 1);
        giveHeartItem(player);
        player.sendMessage(ChatColor.GREEN + "You took out a heart. Right-click it to use it.");
        return true;
    }

    @EventHandler
    public void onUseHeart(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        ItemStack item = event.getItem();
        if (item == null || event.getHand() == null || !isHeartItem(item)) {
            return;
        }
        event.setCancelled(true);

        Player player = event.getPlayer();
        int hearts = getHearts(player);
        if (hearts >= maxHearts) {
            player.sendMessage(ChatColor.RED + "You already have the maximum of " + maxHearts + " hearts.");
            return;
        }
        ItemStack rest = item.clone();
        rest.setAmount(item.getAmount() - 1);
        player.getInventory().setItem(event.getHand(), rest.getAmount() > 0 ? rest : new ItemStack(Material.AIR));
        setHearts(player, hearts + 1);
        player.sendMessage(ChatColor.GREEN + "You now have " + (hearts + 1) + " hearts.");
    }

    private boolean isHeartItem(ItemStack item) {
        return item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer().has(heartItemKey, PersistentDataType.BYTE);
    }

    private void giveHeartItem(Player player) {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.RED + "Heart");
        meta.setLore(List.of(ChatColor.GRAY + "Right-click to get one more heart"));
        meta.getPersistentDataContainer().set(heartItemKey, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
        // Falls on the ground when the inventory is full. Dead players lose what is in it.
        for (ItemStack rest : player.isDead() ? List.of(item) : player.getInventory().addItem(item).values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), rest);
        }
    }
}
