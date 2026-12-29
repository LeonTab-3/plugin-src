package com.leontab.manhunt;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** The runner wins by killing the ender dragon, everyone else wins by killing the runner. */
public class ManHuntPlugin extends JavaPlugin implements Listener {

    private NamespacedKey compassKey;
    private UUID runner; // null = no hunt
    private String runnerName;
    // Where the runner was last seen in every world, for hunters who are in a different world
    private final Map<UUID, Location> lastSeen = new HashMap<>();

    @Override
    public void onEnable() {
        compassKey = new NamespacedKey(this, "compass");
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::watchRunner, 20, 20);
    }

    @Override
    public void onDisable() {
        endHunt();
    }

    boolean isRunning() {
        return runner != null;
    }

    private boolean isRunner(Player player) {
        return player.getUniqueId().equals(runner);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 2 && args[0].equalsIgnoreCase("start")) {
            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage(ChatColor.RED + args[1] + " is not online.");
            } else if (isRunning()) {
                sender.sendMessage(ChatColor.RED + "There already is a manhunt.");
            } else if (Bukkit.getOnlinePlayers().size() < 2) {
                sender.sendMessage(ChatColor.RED + "Nobody is here to hunt.");
            } else {
                start(target);
            }
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("stop")) {
            if (isRunning()) {
                endHunt();
                Bukkit.broadcastMessage(ChatColor.YELLOW + "The manhunt was stopped.");
            } else {
                sender.sendMessage(ChatColor.RED + "There is no manhunt.");
            }
            return true;
        }
        return false;
    }

    private void start(Player target) {
        runner = target.getUniqueId();
        runnerName = target.getName();
        watchRunner();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!isRunner(player)) {
                giveCompass(player);
            }
        }
        Bukkit.broadcastMessage(ChatColor.GOLD + "The manhunt begins! " + runnerName
                + " must kill the ender dragon. Everyone else: stop them!");
    }

    private void endHunt() {
        runner = null;
        lastSeen.clear();
        Bukkit.getOnlinePlayers().forEach(this::removeCompass);
    }

    private void watchRunner() {
        Player player = runner == null ? null : Bukkit.getPlayer(runner);
        if (player != null) {
            lastSeen.put(player.getWorld().getUID(), player.getLocation());
        }
    }

    boolean isCompass(ItemStack item) {
        return item != null && item.getType() == Material.COMPASS && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer().has(compassKey, PersistentDataType.BYTE);
    }

    private void giveCompass(Player player) {
        removeCompass(player);
        ItemStack compass = new ItemStack(Material.COMPASS);
        CompassMeta meta = (CompassMeta) compass.getItemMeta();
        meta.setDisplayName(ChatColor.RED + "Hunter's compass");
        meta.getPersistentDataContainer().set(compassKey, PersistentDataType.BYTE, (byte) 1);
        compass.setItemMeta(meta);
        for (ItemStack rest : player.getInventory().addItem(compass).values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), rest);
        }
        player.sendMessage(ChatColor.YELLOW + "Right-click with the compass to find " + runnerName + ".");
    }

    private void removeCompass(Player player) {
        for (int slot = 0; slot < player.getInventory().getSize(); slot++) {
            if (isCompass(player.getInventory().getItem(slot))) {
                player.getInventory().setItem(slot, null);
            }
        }
    }

    @EventHandler
    public void onUseCompass(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK
                || !isRunning() || isRunner(event.getPlayer()) || !isCompass(event.getItem())) {
            return;
        }
        event.setCancelled(true);
        Player hunter = event.getPlayer();
        watchRunner();
        World world = hunter.getWorld();
        Location target = lastSeen.get(world.getUID());
        if (target == null) {
            hunter.sendMessage(ChatColor.RED + runnerName + " has never been in this world.");
            return;
        }
        ItemStack compass = event.getItem();
        CompassMeta meta = (CompassMeta) compass.getItemMeta();
        meta.setLodestone(target);
        meta.setLodestoneTracked(false); // Works without a real lodestone, also in the Nether
        compass.setItemMeta(meta);
        Player online = Bukkit.getPlayer(runner);
        boolean here = online != null && online.getWorld().equals(world);
        hunter.sendMessage(here ? ChatColor.GREEN + "The compass points to " + runnerName + "."
                : ChatColor.YELLOW + "The compass points to where " + runnerName + " was last seen in this world.");
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        event.getDrops().removeIf(this::isCompass); // Hunters get a new one when they respawn
        if (isRunning() && isRunner(event.getEntity())) {
            Bukkit.broadcastMessage(ChatColor.RED + runnerName + " is dead. The hunters win!");
            endHunt();
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDragonDeath(EntityDeathEvent event) {
        if (isRunning() && event.getEntityType() == EntityType.ENDER_DRAGON) {
            Bukkit.broadcastMessage(ChatColor.GREEN + "The ender dragon is dead. " + runnerName + " wins!");
            endHunt();
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        if (isRunning() && !isRunner(event.getPlayer())) {
            giveCompass(event.getPlayer());
        }
    }

    // Players who join later hunt too. An old compass from an earlier hunt goes away.
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (isRunning() && !isRunner(event.getPlayer())) {
            giveCompass(event.getPlayer());
        } else {
            removeCompass(event.getPlayer());
        }
    }
}
