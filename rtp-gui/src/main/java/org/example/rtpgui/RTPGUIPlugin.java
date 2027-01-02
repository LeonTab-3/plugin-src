package org.example.rtpgui;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class RTPGUIPlugin extends JavaPlugin implements Listener {

    private static final long COOLDOWN_TIME = 150 * 1000; // 2.5 minutes in milliseconds
    private static final int RADIUS = 5780;
    private static final int MAX_ATTEMPTS = 10; // Every attempt may generate a chunk, so keep this low

    private final Map<UUID, Long> teleportCooldowns = new HashMap<>();
    // Running countdowns
    private final Map<UUID, BukkitTask> pendingTeleports = new HashMap<>();
    private final Random random = new Random();

    // Marks our own GUI, so that a renamed chest is never mistaken for it
    private static class RTPHolder implements InventoryHolder {
        private Inventory inventory;

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getCommand("rtp").setExecutor(new RTPCommand(this));
    }

    @Override
    public void onDisable() {
        // Without the plugin nothing would stop players from taking the items out of the menu
        for (Player player : Bukkit.getOnlinePlayers()) {
            Inventory open = player.getOpenInventory().getTopInventory();
            if (open != null && open.getHolder() instanceof RTPHolder) {
                player.closeInventory();
            }
        }
    }

    public void openRTPGUI(Player player) {
        RTPHolder holder = new RTPHolder();
        Inventory gui = Bukkit.createInventory(holder, 27, "Random Teleport");
        holder.inventory = gui;

        for (int i = 0; i < gui.getSize(); i++) {
            gui.setItem(i, createEmptyGlassPane());
        }
        gui.setItem(13, createRTPItem()); // Center item in the middle row

        player.openInventory(gui);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof RTPHolder)) {
            return;
        }
        event.setCancelled(true);

        if (event.getRawSlot() != 13) {
            return;
        }
        Player player = (Player) event.getWhoClicked();

        long remaining = teleportCooldowns.getOrDefault(player.getUniqueId(), 0L) - System.currentTimeMillis();
        if (remaining > 0) {
            player.sendMessage(ChatColor.RED + "You need to wait " + (remaining + 999) / 1000 + " seconds before teleporting again.");
            return;
        }

        // Close one tick later, because Bukkit does not allow it during the click itself
        Bukkit.getScheduler().runTask(this, () -> player.closeInventory());

        // Clicking twice must not start two countdowns
        if (!pendingTeleports.containsKey(player.getUniqueId())) {
            startCountdown(player);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof RTPHolder) {
            event.setCancelled(true);
        }
    }

    // Moving cancels the teleport, looking around does not
    @EventHandler(ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        if (pendingTeleports.isEmpty() || event.getTo() == null) {
            return;
        }
        if (event.getFrom().toVector().equals(event.getTo().toVector())) {
            return;
        }
        cancelCountdown(event.getPlayer());
    }

    // Teleports do not fire a PlayerMoveEvent. Our own teleport stops the countdown before it starts.
    @EventHandler(ignoreCancelled = true)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        cancelCountdown(event.getPlayer());
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        cancelCountdown(event.getEntity());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        stopCountdown(event.getPlayer());
        long now = System.currentTimeMillis();
        teleportCooldowns.values().removeIf(end -> end <= now);
    }

    private void cancelCountdown(Player player) {
        if (stopCountdown(player)) {
            player.sendMessage("§4§l[RTP] Teleportation canceled.");
        }
    }

    private boolean stopCountdown(Player player) {
        BukkitTask task = pendingTeleports.remove(player.getUniqueId());
        if (task == null) {
            return false;
        }
        task.cancel();
        return true;
    }

    private void startCountdown(Player player) {
        player.sendMessage("§7[RTP] §eTeleporting in 3 seconds...");

        BukkitTask task = new BukkitRunnable() {
            int countdown = 3;

            @Override
            public void run() {
                if (countdown > 0) {
                    player.sendMessage("§7[RTP] §e" + countdown);
                    countdown--;
                    return;
                }
                stopCountdown(player);
                teleportPlayer(player);
            }
        }.runTaskTimer(this, 0, 20); // Run every second (20 ticks)
        pendingTeleports.put(player.getUniqueId(), task);
    }

    private void teleportPlayer(Player player) {
        if (player.isDead()) {
            return;
        }

        Location randomLocation = findSafeLocation(getOverworld(player));
        if (randomLocation == null) {
            player.sendMessage("§4§l[RTP] No safe place found. Please try again.");
            return;
        }

        if (player.teleport(randomLocation)) {
            player.sendMessage("§7[RTP] §eYou have been teleported to a random location!");
            teleportCooldowns.put(player.getUniqueId(), System.currentTimeMillis() + COOLDOWN_TIME);
        }
    }

    // In the Nether the highest block is the bedrock roof, so players from other dimensions go to the main world
    private World getOverworld(Player player) {
        World world = player.getWorld();
        return world.getEnvironment() == World.Environment.NORMAL ? world : Bukkit.getWorlds().get(0);
    }

    private Location findSafeLocation(World world) {
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            int x = random.nextInt(RADIUS * 2) - RADIUS;
            int z = random.nextInt(RADIUS * 2) - RADIUS;

            // Check the border first, so no chunk is generated for nothing
            if (!world.getWorldBorder().isInside(new Location(world, x + 0.5, 0, z + 0.5))) {
                continue;
            }

            Block ground = world.getHighestBlockAt(x, z);
            if (isSafeGround(ground.getType())) {
                // Stand on top of the block, in its center
                return ground.getLocation().add(0.5, 1, 0.5);
            }
        }
        return null;
    }

    private boolean isSafeGround(Material material) {
        switch (material) {
            case CACTUS:
            case MAGMA_BLOCK:
            case CAMPFIRE:
            case SOUL_CAMPFIRE:
            case POWDER_SNOW:
                return false;
            default:
                return material.isSolid(); // Not solid: water, lava, fire, air
        }
    }

    private ItemStack createRTPItem() {
        ItemStack rtpItem = new ItemStack(Material.GRASS_BLOCK);
        ItemMeta rtpMeta = rtpItem.getItemMeta();
        rtpMeta.setDisplayName("§c§lOverworld rtp");
        rtpItem.setItemMeta(rtpMeta);
        return rtpItem;
    }

    private ItemStack createEmptyGlassPane() {
        ItemStack pane = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta meta = pane.getItemMeta();
        meta.setDisplayName(" ");
        pane.setItemMeta(meta);
        return pane;
    }
}
