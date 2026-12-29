package com.leontab.zipline;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class ZiplinePlugin extends JavaPlugin implements Listener {

    private static final int MIN_WIDTH = 5;
    private static final int VIEW_DISTANCE = 48;

    /** A player on the rope, sitting on something that nobody sees. */
    private static class Ride {
        final Line line;
        final ArmorStand seat;
        double distance;

        Ride(Line line, ArmorStand seat) {
            this.line = line;
            this.seat = seat;
        }
    }

    private final List<Line> lines = new ArrayList<>();
    private final Map<UUID, Block> firstFences = new HashMap<>();
    private final Map<UUID, Ride> rides = new HashMap<>();
    private NamespacedKey key;
    private File dataFile;
    private int maxLength;
    private double speed; // Blocks per tick

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "zipline");
        maxLength = Math.max(MIN_WIDTH, Math.min(200, getConfig().getInt("max-length", 80)));
        speed = Math.max(2, Math.min(30, getConfig().getDouble("speed", 14))) / 20;
        dataFile = new File(getDataFolder(), "ziplines.yml");
        lines.clear();
        for (String line : read(dataFile).getStringList("ziplines")) {
            lines.add(Line.parse(line));
        }
        ShapedRecipe recipe = new ShapedRecipe(key, createItem());
        recipe.shape("I I", "LLL");
        recipe.setIngredient('I', Material.IRON_INGOT);
        recipe.setIngredient('L', Material.LEAD);
        getServer().addRecipe(recipe);
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::moveRiders, 1, 1);
        getServer().getScheduler().runTaskTimer(this, this::checkLines, 20, 20);
    }

    // Otherwise a /reload would try to add the recipe a second time
    @Override
    public void onDisable() {
        getServer().removeRecipe(key);
        List.copyOf(rides.keySet()).forEach(this::stop);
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

    private void save() {
        YamlConfiguration data = new YamlConfiguration();
        data.set("ziplines", lines.stream().map(Line::toString).toList());
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + dataFile, e);
        }
    }

    ItemStack createItem() {
        // An item that nothing is made of
        ItemStack item = new ItemStack(Material.WARPED_FUNGUS_ON_A_STICK);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Zipline");
        meta.setLore(List.of(ChatColor.GRAY + "Right-click two fences"));
        meta.setUnbreakable(true);
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
        return item;
    }

    private boolean isZipline(ItemStack item) {
        return item != null && item.getType() == Material.WARPED_FUNGUS_ON_A_STICK && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    List<Line> getLines() {
        return lines;
    }

    boolean isRiding(Player player) {
        return rides.containsKey(player.getUniqueId());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(ChatColor.GOLD + "Zipline: " + ChatColor.YELLOW + "craft it from two iron ingots with three "
                + "leads below them and right-click two fences with it, up to " + maxLength + " blocks apart. "
                + "Right-click the higher fence with an empty hand to ride, and sneak to let go.");
        return true;
    }

    private static boolean isFence(Block block) {
        return block.getType().name().endsWith("_FENCE");
    }

    // Protected areas cancel the click before this
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onClick(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND || block == null
                || !isFence(block)) {
            return;
        }
        Player player = event.getPlayer();
        if (isZipline(event.getItem())) {
            event.setCancelled(true);
            clickWithRope(player, block, event.getItem());
        } else if (event.getItem() == null && !player.isSneaking() && !isRiding(player) && ride(player, block)) {
            event.setCancelled(true);
        }
    }

    private void clickWithRope(Player player, Block block, ItemStack item) {
        Block first = firstFences.remove(player.getUniqueId());
        if (first == null || !first.getWorld().equals(block.getWorld()) || !isFence(first)) {
            firstFences.put(player.getUniqueId(), block);
            player.sendMessage(ChatColor.YELLOW + "Now right-click the other fence.");
            return;
        }
        if (first.equals(block)) {
            player.sendMessage(ChatColor.YELLOW + "You took the rope off again.");
            return;
        }
        Line line = Line.between(block.getWorld().getName(), corner(first), corner(block));
        if (line.length() > maxLength) {
            player.sendMessage(ChatColor.RED + "The rope is only " + maxLength + " blocks long.");
        } else if (line.width() < MIN_WIDTH || line.width() < line.top().getY() - line.bottom().getY()) {
            player.sendMessage(ChatColor.RED + "The fences are too close together or the way is too steep.");
        } else if (lines.contains(line) || lines.contains(new Line(line.world(), line.bottom(), line.top()))) {
            player.sendMessage(ChatColor.RED + "There already is a zipline.");
        } else if (!isFree(line, block.getWorld())) {
            player.sendMessage(ChatColor.RED + "There is something in the way.");
        } else {
            lines.add(line);
            save();
            item.setAmount(item.getAmount() - 1);
            player.sendMessage(ChatColor.GREEN + "The zipline is ready. Right-click the higher fence with an empty "
                    + "hand to ride.");
        }
    }

    private static Vector corner(Block block) {
        return new Vector(block.getX(), block.getY(), block.getZ());
    }

    private static boolean isFree(Line line, World world) {
        for (double distance = 0; distance <= line.length(); distance += 0.5) {
            if (!isFree(line.at(distance).toLocation(world))) {
                return false;
            }
        }
        return true;
    }

    /** Whether a player has room here. */
    private static boolean isFree(Location location) {
        Block block = location.getBlock();
        return !block.getType().isSolid() && !block.getRelative(BlockFace.UP).getType().isSolid();
    }

    /** Returns false if no zipline touches this fence. */
    private boolean ride(Player player, Block fence) {
        String world = fence.getWorld().getName();
        Vector corner = corner(fence);
        Vector view = player.getLocation().getDirection();
        // If several start here, the player takes the one they look at
        Line line = lines.stream().filter(other -> other.world().equals(world) && other.top().equals(corner))
                .max(Comparator.comparingDouble(other -> other.bottom().clone().subtract(other.top()).normalize()
                        .dot(view))).orElse(null);
        if (line == null) {
            boolean isEnd = lines.stream().anyMatch(other -> other.world().equals(world)
                    && other.bottom().equals(corner));
            if (isEnd) {
                player.sendMessage(ChatColor.RED + "This is the lower end. Start at the other one.");
            }
            return isEnd;
        }
        if (player.isInsideVehicle() || !player.hasPermission("zipline.use")) {
            player.sendMessage(ChatColor.RED + "You cannot ride right now.");
            return true;
        }
        ArmorStand seat = fence.getWorld().spawn(line.at(0).toLocation(fence.getWorld()), ArmorStand.class, stand -> {
            stand.setVisible(false);
            stand.setSmall(true);
            stand.setInvulnerable(true);
            stand.setPersistent(false); // Never left behind in the world after a crash
        });
        if (!seat.addPassenger(player)) {
            seat.remove();
            return true;
        }
        rides.put(player.getUniqueId(), new Ride(line, seat));
        player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_ELYTRA, 1, 1.5f);
        return true;
    }

    private void moveRiders() {
        for (UUID id : List.copyOf(rides.keySet())) {
            Player player = Bukkit.getPlayer(id);
            Ride ride = rides.get(id);
            // Sneaking, dying and teleporting all end up here
            if (player == null || !ride.seat.isValid() || !ride.seat.getPassengers().contains(player)
                    || !lines.contains(ride.line)) {
                stop(id);
                continue;
            }
            player.setFallDistance(0);
            Vector now = ride.seat.getLocation().toVector();
            if (ride.distance >= ride.line.length()) {
                Location end = ride.line.at(ride.distance).toLocation(player.getWorld(), player.getLocation().getYaw(),
                        player.getLocation().getPitch());
                stop(id);
                if (isFree(end)) {
                    player.teleport(end);
                }
                continue;
            }
            // Somebody has built a wall
            if (now.distanceSquared(ride.line.at(ride.distance)) > 4) {
                stop(id);
                continue;
            }
            ride.distance += speed;
            ride.seat.setVelocity(ride.line.at(ride.distance).subtract(now));
        }
    }

    private void stop(UUID id) {
        Ride ride = rides.remove(id);
        if (ride != null) {
            ride.seat.eject();
            ride.seat.remove();
        }
    }

    /** Draws the ropes and removes those without a fence, no matter how it disappeared. */
    void checkLines() {
        boolean changed = false;
        for (Line line : List.copyOf(lines)) {
            World world = Bukkit.getWorld(line.world());
            if (world == null) {
                continue;
            }
            if (isGone(world, line.top()) || isGone(world, line.bottom())) {
                lines.remove(line);
                Vector end = isGone(world, line.top()) ? line.top() : line.bottom();
                world.dropItem(end.toLocation(world).add(0.5, 0.5, 0.5), createItem());
                changed = true;
                continue;
            }
            draw(world, line);
        }
        if (changed) {
            save();
        }
    }

    private static boolean isGone(World world, Vector corner) {
        return world.isChunkLoaded(corner.getBlockX() >> 4, corner.getBlockZ() >> 4)
                && !isFence(corner.toLocation(world).getBlock());
    }

    private void draw(World world, Line line) {
        for (Player player : world.getPlayers()) {
            Vector eyes = player.getEyeLocation().toVector();
            for (double distance = 0; distance <= line.length(); distance++) {
                Vector point = line.at(distance);
                if (point.distanceSquared(eyes) < VIEW_DISTANCE * VIEW_DISTANCE) {
                    player.spawnParticle(Particle.END_ROD, point.toLocation(world), 1, 0, 0, 0, 0);
                }
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        firstFences.remove(event.getPlayer().getUniqueId());
        stop(event.getPlayer().getUniqueId());
    }
}
