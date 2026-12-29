package com.leontab.deathchest;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

public class DeathChestPlugin extends JavaPlugin implements Listener {

    // An ender chest survives explosions, and hoppers cannot empty it
    static final Material CHEST = Material.ENDER_CHEST;
    private static final int SIZE = 54;
    private static final int SEARCH_HEIGHT = 10;

    // Small plants and the like that the chest may replace.
    // Compared by name, because short grass is called GRASS up to 1.20.2 and SHORT_GRASS after that.
    private static final Set<String> REPLACEABLE = Set.of(
            "GRASS", "SHORT_GRASS", "FERN", "DEAD_BUSH", "SEAGRASS", "SNOW", "FIRE", "SOUL_FIRE", "VINE");

    private final Map<BlockKey, DeathChest> chests = new HashMap<>();
    private long protectMillis;
    private long expireMillis;
    private File dataFile;
    private boolean loaded; // Saving before that would delete everything in the file

    @Override
    public void onEnable() {
        loaded = false;
        saveDefaultConfig();
        protectMillis = Math.max(0, getConfig().getLong("protect-minutes", 5)) * 60_000;
        expireMillis = Math.max(0, getConfig().getLong("expire-minutes", 30)) * 60_000;

        dataFile = new File(getDataFolder(), "chests.yml");
        loadChests();
        loaded = true;

        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> removeExpired(System.currentTimeMillis()), 200, 200);
    }

    @Override
    public void onDisable() {
        if (loaded) {
            saveChests();
        }
    }

    // Runs late, so that items added or removed by other plugins are already settled
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        if (event.getKeepInventory()) {
            return;
        }
        List<ItemStack> items = new ArrayList<>();
        for (ItemStack item : event.getDrops()) {
            if (item != null && !item.getType().isAir()) {
                items.add(item);
            }
        }
        if (items.isEmpty()) {
            return;
        }

        Player player = event.getEntity();
        Block block = findPlace(player.getLocation());
        if (block == null) {
            return; // No room, for example in the void: the items drop as usual
        }

        DeathChest chest = new DeathChest(BlockKey.of(block), player.getUniqueId(), player.getName(),
                System.currentTimeMillis());
        createInventory(chest);
        Map<Integer, ItemStack> tooMuch = chest.getInventory().addItem(items.toArray(new ItemStack[0]));

        event.getDrops().clear();
        event.getDrops().addAll(tooMuch.values());
        block.setType(CHEST);
        chests.put(chest.position, chest);
        saveChests();

        player.sendMessage(ChatColor.GRAY + "[DeathChest] " + ChatColor.YELLOW + "Your items are in a chest at "
                + chest.position + ".");
        if (protectMillis > 0) {
            player.sendMessage(ChatColor.GRAY + "[DeathChest] " + ChatColor.YELLOW + "Only you can open it for "
                    + protectMillis / 60_000 + " minutes.");
        }
    }

    private Block findPlace(Location death) {
        World world = death.getWorld();
        int y = death.getBlockY();
        if (y < world.getMinHeight()) {
            return null;
        }
        for (int i = 0; i <= SEARCH_HEIGHT && y + i < world.getMaxHeight(); i++) {
            Block block = world.getBlockAt(death.getBlockX(), y + i, death.getBlockZ());
            Material type = block.getType();
            if (type.isAir() || type == Material.WATER || type == Material.LAVA || REPLACEABLE.contains(type.name())) {
                return block;
            }
        }
        return null;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getClickedBlock() == null) {
            return;
        }
        DeathChest chest = chests.get(BlockKey.of(event.getClickedBlock()));
        if (chest == null) {
            return;
        }
        // Otherwise the player's own ender chest would open
        event.setCancelled(true);
        event.setUseInteractedBlock(Event.Result.DENY);

        if (mayOpen(event.getPlayer(), chest)) {
            event.getPlayer().openInventory(chest.getInventory());
        }
    }

    private boolean mayOpen(Player player, DeathChest chest) {
        if (player.getUniqueId().equals(chest.owner) || player.hasPermission("deathchest.open.others")) {
            return true;
        }
        long left = chest.createdAt + protectMillis - System.currentTimeMillis();
        if (left <= 0) {
            return true;
        }
        player.sendMessage(ChatColor.RED + "This chest belongs to " + chest.ownerName + ". It opens for everyone in "
                + (left + 999) / 1000 + " seconds.");
        return false;
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof DeathChest chest) || !chests.containsKey(chest.position)) {
            return;
        }
        if (chest.getInventory().isEmpty()) {
            removeChest(chest);
        }
        saveChests();
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        DeathChest chest = chests.get(BlockKey.of(event.getBlock()));
        if (chest == null) {
            return;
        }
        // Always cancelled, so that the ender chest itself never drops obsidian
        event.setCancelled(true);
        if (mayOpen(event.getPlayer(), chest)) {
            removeChest(chest);
            saveChests();
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(block -> chests.containsKey(BlockKey.of(block)));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(block -> chests.containsKey(BlockKey.of(block)));
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityChangeBlock(EntityChangeBlockEvent event) {
        if (chests.containsKey(BlockKey.of(event.getBlock()))) {
            event.setCancelled(true);
        }
    }

    void removeExpired(long now) {
        if (expireMillis == 0) {
            return;
        }
        List<DeathChest> expired = new ArrayList<>();
        for (DeathChest chest : chests.values()) {
            // A world that is not loaded right now keeps its chests until it is back
            if (now - chest.createdAt >= expireMillis && Bukkit.getWorld(chest.position.world()) != null) {
                expired.add(chest);
            }
        }
        if (!expired.isEmpty()) {
            expired.forEach(this::removeChest);
            saveChests();
        }
    }

    /** Takes the block away and drops whatever is still inside. */
    private void removeChest(DeathChest chest) {
        // Removed first: closing the inventory below calls onClose again
        chests.remove(chest.position);
        for (HumanEntity viewer : new ArrayList<>(chest.getInventory().getViewers())) {
            viewer.closeInventory();
        }

        World world = Bukkit.getWorld(chest.position.world());
        if (world == null) {
            return;
        }
        Block block = world.getBlockAt(chest.position.x(), chest.position.y(), chest.position.z());
        if (block.getType() == CHEST) {
            block.setType(Material.AIR);
        }
        for (ItemStack item : chest.getInventory().getContents()) {
            if (item != null && !item.getType().isAir()) {
                world.dropItemNaturally(block.getLocation(), item);
            }
        }
        chest.getInventory().clear();
    }

    private void createInventory(DeathChest chest) {
        chest.setInventory(Bukkit.createInventory(chest, SIZE, "Items of " + chest.ownerName));
    }

    private void loadChests() {
        ConfigurationSection all = read(dataFile).getConfigurationSection("chests");
        if (all == null) {
            return;
        }
        for (String id : all.getKeys(false)) {
            ConfigurationSection data = all.getConfigurationSection(id);
            BlockKey position = new BlockKey(data.getString("world"), data.getInt("x"), data.getInt("y"), data.getInt("z"));
            DeathChest chest = new DeathChest(position, UUID.fromString(data.getString("owner")),
                    data.getString("owner-name"), data.getLong("created-at"));
            createInventory(chest);
            Inventory inventory = chest.getInventory();
            for (Object item : data.getList("items", List.of())) {
                if (item instanceof ItemStack stack) {
                    inventory.addItem(stack);
                }
            }
            chests.put(position, chest);
        }
    }

    private void saveChests() {
        YamlConfiguration data = new YamlConfiguration();
        int id = 0;
        for (DeathChest chest : chests.values()) {
            String path = "chests." + id++ + ".";
            data.set(path + "world", chest.position.world());
            data.set(path + "x", chest.position.x());
            data.set(path + "y", chest.position.y());
            data.set(path + "z", chest.position.z());
            data.set(path + "owner", chest.owner.toString());
            data.set(path + "owner-name", chest.ownerName);
            data.set(path + "created-at", chest.createdAt);
            List<ItemStack> items = new ArrayList<>();
            for (ItemStack item : chest.getInventory().getContents()) {
                if (item != null && !item.getType().isAir()) {
                    items.add(item);
                }
            }
            data.set(path + "items", items);
        }
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + dataFile, e);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players have death chests.");
            return true;
        }
        boolean found = false;
        for (DeathChest chest : chests.values()) {
            if (chest.owner.equals(player.getUniqueId())) {
                player.sendMessage(ChatColor.GRAY + "[DeathChest] " + ChatColor.YELLOW + chest.position);
                found = true;
            }
        }
        if (!found) {
            player.sendMessage(ChatColor.GRAY + "[DeathChest] " + ChatColor.YELLOW + "You have no death chests.");
        }
        return true;
    }

    /** A damaged file is kept under another name, because the next save would overwrite it. */
    private YamlConfiguration read(File file) {
        YamlConfiguration data = new YamlConfiguration();
        if (!file.exists()) {
            return data;
        }
        try {
            data.load(file);
        } catch (IOException e) {
            // The file may be fine, so nothing may overwrite it. This stops the plugin.
            throw new IllegalStateException("Could not read " + file, e);
        } catch (InvalidConfigurationException e) {
            File copy = new File(file.getPath() + ".broken-" + System.currentTimeMillis());
            if (!file.renameTo(copy)) {
                throw new IllegalStateException("Could not read " + file + " and not rename it", e);
            }
            getLogger().log(Level.SEVERE, "Could not read " + file + ". It is kept as " + copy.getName() + ".", e);
        }
        return data;
    }
}
