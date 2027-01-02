package com.leontab.gungame;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.logging.Level;

/** Players need an empty inventory to join, so nobody can lose their own items. */
public class GunGamePlugin extends JavaPlugin implements Listener {

    private final Random random = new Random();
    private final List<Player> joined = new ArrayList<>();
    private final Map<Player, Integer> levels = new HashMap<>(); // Everybody who plays
    // Where the players were before the round. Who is dead at the end goes back after respawning.
    private final Map<UUID, Location> back = new HashMap<>();
    private final List<Location> spawns = new ArrayList<>();
    private List<Material> weapons;
    private ItemStack reward;
    private boolean running;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        weapons = new ArrayList<>();
        for (String name : getConfig().getStringList("weapons")) {
            Material weapon = Material.matchMaterial(name);
            if (weapon != null && weapon.isItem() && !weapon.isAir()) {
                weapons.add(weapon);
            } else {
                getLogger().warning("The weapon \"" + name + "\" in the config.yml does not exist.");
            }
        }
        if (weapons.isEmpty()) {
            weapons.add(Material.IRON_SWORD);
        }
        reward = parseReward(getConfig().getString("reward", "DIAMOND 5"));
        // The worlds of other plugins are only loaded after all plugins have started
        getServer().getScheduler().runTask(this, () -> {
            reloadConfig(); // A place in a world that was not there yet is missing
            for (Object spawn : getConfig().getList("spawns", List.of())) {
                if (spawn instanceof Location location) {
                    spawns.add(location);
                }
            }
        });
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        endGame();
    }

    /** A damaged file is kept under another name, because saving would overwrite all settings in it. */
    @Override
    public void saveConfig() {
        File file = new File(getDataFolder(), "config.yml");
        try {
            if (file.exists()) {
                new YamlConfiguration().load(file);
            }
        } catch (IOException | InvalidConfigurationException e) {
            File copy = new File(file.getPath() + ".broken-" + System.currentTimeMillis());
            if (!file.renameTo(copy)) {
                getLogger().log(Level.SEVERE, "Could not read " + file + ", so nothing was saved.", e);
                return;
            }
            getLogger().log(Level.SEVERE, "Could not read " + file + ". It is kept as " + copy.getName() + ".", e);
        }
        super.saveConfig();
    }

    private ItemStack parseReward(String line) {
        String[] parts = line.trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        try {
            int amount = Integer.parseInt(parts[1]);
            if (material != null && material.isItem() && !material.isAir() && amount >= 1
                    && amount <= material.getMaxStackSize()) {
                return new ItemStack(material, amount);
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            // Handled below
        }
        getLogger().warning("The reward \"" + line + "\" in the config.yml is wrong, using DIAMOND 5.");
        return new ItemStack(Material.DIAMOND, 5);
    }

    boolean isRunning() {
        return running;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player) {
                joinOrLeave(player);
            } else {
                sender.sendMessage("Only players can join.");
            }
            return true;
        }
        String action = args[0].toLowerCase();
        if (args.length != 1 || !List.of("start", "stop", "addspawn").contains(action)) {
            return false;
        }
        if (!sender.hasPermission("gungame.manage")) {
            sender.sendMessage(ChatColor.RED + "You are not allowed to do this.");
        } else if (action.equals("addspawn")) {
            if (sender instanceof Player player) {
                spawns.add(player.getLocation());
                getConfig().set("spawns", spawns);
                saveConfig();
                player.sendMessage(ChatColor.GREEN + "Players can spawn here now. Spawns: " + spawns.size());
            } else {
                sender.sendMessage("Only players can add a spawn, because it needs a place.");
            }
        } else if (action.equals("stop")) {
            if (running) {
                broadcast(ChatColor.YELLOW + "The game was stopped.");
                endGame();
            } else {
                sender.sendMessage(ChatColor.RED + "There is no game.");
            }
        } else if (running) {
            sender.sendMessage(ChatColor.RED + "The game is already running.");
        } else if (spawns.stream().noneMatch(Location::isWorldLoaded)) {
            sender.sendMessage(ChatColor.RED + "Set at least one place first with /gungame addspawn.");
        } else {
            start(sender);
        }
        return true;
    }

    private void joinOrLeave(Player player) {
        if (running) {
            player.sendMessage(ChatColor.RED + "The game is already running.");
        } else if (joined.remove(player)) {
            player.sendMessage(ChatColor.YELLOW + "You left the game.");
        } else if (!player.getInventory().isEmpty()) {
            player.sendMessage(ChatColor.RED + "Put all your items into a chest first.");
        } else {
            joined.add(player);
            Bukkit.broadcastMessage(ChatColor.GREEN + player.getName() + " joined Gun Game (" + joined.size()
                    + (joined.size() == 1 ? " player" : " players") + "). Join with /gungame!");
        }
    }

    private void start(CommandSender sender) {
        // They could have picked up something since they joined
        for (Player player : List.copyOf(joined)) {
            if (!player.getInventory().isEmpty() || player.isDead()) {
                joined.remove(player);
                player.sendMessage(ChatColor.RED + "You are not in the game, because you have items with you.");
            }
        }
        if (joined.size() < 2) {
            sender.sendMessage(ChatColor.RED + "At least 2 players with an empty inventory have to join with /gungame.");
            return;
        }
        running = true;
        for (Player player : joined) {
            levels.put(player, 0);
            back.put(player.getUniqueId(), player.getLocation());
            player.closeInventory();
            player.teleport(randomSpawn());
            giveWeapon(player);
        }
        joined.clear();
        broadcast(ChatColor.YELLOW + "Every kill gives you the next weapon. After " + weapons.size() + " kills you win!");
    }

    private Location randomSpawn() {
        List<Location> loaded = spawns.stream().filter(Location::isWorldLoaded).toList();
        return loaded.get(random.nextInt(loaded.size()));
    }

    private void giveWeapon(Player player) {
        int level = levels.get(player);
        ItemStack weapon = new ItemStack(weapons.get(level));
        ItemMeta meta = weapon.getItemMeta();
        meta.setUnbreakable(true);
        meta.setDisplayName(ChatColor.GOLD + "Weapon " + (level + 1) + " of " + weapons.size());
        weapon.setItemMeta(meta);
        player.getInventory().clear();
        player.getInventory().setItem(0, weapon);
        player.getInventory().setHeldItemSlot(0);
        if (weapon.getType() == Material.BOW || weapon.getType() == Material.CROSSBOW) {
            player.getInventory().setItem(8, new ItemStack(Material.ARROW, 64));
        }
    }

    private void broadcast(String message) {
        levels.keySet().forEach(player -> player.sendMessage(message));
    }

    private void endGame() {
        joined.clear();
        if (!running) {
            return;
        }
        running = false;
        List.copyOf(levels.keySet()).forEach(this::sendBack);
    }

    private void sendBack(Player player) {
        levels.remove(player);
        player.getInventory().clear();
        if (!player.isDead()) {
            player.teleport(back.remove(player.getUniqueId()));
        }
    }

    private void win(Player winner) {
        Bukkit.broadcastMessage(ChatColor.GOLD + winner.getName() + " won Gun Game!");
        endGame();
        winner.getInventory().addItem(reward.clone()); // The inventory is empty now
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        if (!levels.containsKey(victim)) {
            return;
        }
        event.getDrops().clear();
        event.setKeepInventory(true);
        event.setKeepLevel(true);
        event.setDroppedExp(0);
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim) || !levels.containsKey(killer)) {
            return;
        }
        int level = levels.merge(killer, 1, Integer::sum);
        if (level >= weapons.size()) {
            // The server still works on this death
            getServer().getScheduler().runTask(this, () -> {
                if (running && levels.containsKey(killer)) {
                    win(killer);
                }
            });
            return;
        }
        giveWeapon(killer);
        killer.playSound(killer.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);
        if (level == weapons.size() - 1) {
            broadcast(ChatColor.RED + killer.getName() + " has the last weapon!");
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (levels.containsKey(player)) {
            event.setRespawnLocation(randomSpawn());
            giveWeapon(player); // With new arrows
            return;
        }
        Location location = back.remove(player.getUniqueId());
        if (location != null) {
            event.setRespawnLocation(location);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        joined.remove(player);
        if (!levels.containsKey(player)) {
            return;
        }
        sendBack(player);
        broadcast(ChatColor.YELLOW + player.getName() + " left the game.");
        if (levels.size() == 1) {
            win(levels.keySet().iterator().next());
        }
    }

    // The weapons stay in the game, and the players cannot put anything into chests
    @EventHandler(ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        if (levels.containsKey(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player && levels.containsKey(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onOpen(InventoryOpenEvent event) {
        if (event.getPlayer() instanceof Player player && levels.containsKey(player)) {
            event.setCancelled(true);
        }
    }

    // Item frames could take the weapon
    @EventHandler(ignoreCancelled = true)
    public void onClickEntity(PlayerInteractEntityEvent event) {
        if (levels.containsKey(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    // The click on an armor stand is an event of its own
    @EventHandler(ignoreCancelled = true)
    public void onArmorStand(PlayerArmorStandManipulateEvent event) {
        if (levels.containsKey(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    // The same for pots and shelves
    @EventHandler
    public void onClickBlock(PlayerInteractEvent event) {
        if (event.getClickedBlock() != null && levels.containsKey(event.getPlayer())) {
            event.setUseInteractedBlock(Event.Result.DENY);
        }
    }
}
