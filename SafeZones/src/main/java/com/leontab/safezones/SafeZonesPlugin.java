package com.leontab.safezones;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;

public class SafeZonesPlugin extends JavaPlugin implements Listener {

    private static final int MAX_RADIUS = 1000;

    /** Goes from the bottom to the top of the world. All three things are forbidden until someone allows them. */
    private record Zone(UUID world, int x, int z, int radius, Set<String> allowed) {

        private boolean contains(Location place) {
            double fromX = place.getX() - x - 0.5;
            double fromZ = place.getZ() - z - 0.5;
            return place.getWorld() != null && place.getWorld().getUID().equals(world)
                    && fromX * fromX + fromZ * fromZ <= (double) radius * radius;
        }
    }

    private final Map<String, Zone> zones = new TreeMap<>();
    private DataFile data;

    @Override
    public void onEnable() {
        data = new DataFile(this, "zones.yml");
        for (String name : data.yaml.getKeys(false)) {
            zones.put(name, new Zone(UUID.fromString(data.yaml.getString(name + ".world")),
                    data.yaml.getInt(name + ".x"), data.yaml.getInt(name + ".z"), data.yaml.getInt(name + ".radius"),
                    new TreeSet<>(data.yaml.getStringList(name + ".allowed"))));
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    private void save(String name) {
        Zone zone = zones.get(name);
        data.yaml.set(name, null);
        if (zone != null) {
            data.yaml.set(name + ".world", zone.world().toString());
            data.yaml.set(name + ".x", zone.x());
            data.yaml.set(name + ".z", zone.z());
            data.yaml.set(name + ".radius", zone.radius());
            data.yaml.set(name + ".allowed", List.copyOf(zone.allowed()));
        }
        data.save();
    }

    private boolean isForbidden(Location place, String what) {
        return zones.values().stream().anyMatch(zone -> !zone.allowed().contains(what) && zone.contains(place));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String action = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        String name = args.length < 2 ? "" : args[1].toLowerCase(Locale.ROOT);
        if (action.equals("list") && args.length == 1) {
            sender.sendMessage(ChatColor.YELLOW + (zones.isEmpty() ? "There are no zones yet." : "Zones:"));
            zones.forEach((zone, details) -> sender.sendMessage(ChatColor.WHITE + zone + ": " + details.radius()
                    + " blocks around " + details.x() + ", " + details.z() + ", allowed: "
                    + (details.allowed().isEmpty() ? "nothing" : String.join(", ", details.allowed()))));
            return true;
        }
        if (action.equals("create") && args.length == 3) {
            create(sender, name, args[2]);
            return true;
        }
        boolean isDelete = action.equals("delete") && args.length == 2;
        String what = args.length == 3 ? args[2].toLowerCase(Locale.ROOT) : "";
        if (!isDelete && (!action.equals("toggle") || !List.of("pvp", "build", "monsters").contains(what))) {
            return false;
        }
        Zone zone = zones.get(name);
        if (zone == null) {
            sender.sendMessage(ChatColor.RED + "There is no zone called " + name + ".");
        } else if (isDelete) {
            zones.remove(name);
            save(name);
            sender.sendMessage(ChatColor.YELLOW + "The zone " + name + " is gone.");
        } else {
            boolean nowForbidden = zone.allowed().remove(what);
            if (!nowForbidden) {
                zone.allowed().add(what);
            }
            save(name);
            sender.sendMessage(ChatColor.GREEN + what + " is " + (nowForbidden ? "forbidden" : "allowed") + " in "
                    + name + " now.");
        }
        return true;
    }

    private void create(CommandSender sender, String name, String radius) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can create a zone, because it needs a place.");
        } else if (!name.matches("[a-z0-9_-]{1,20}")) {
            player.sendMessage(ChatColor.RED + "A name has up to 20 letters, digits, - or _.");
        } else if (!radius.matches("[1-9][0-9]{0,3}") || Integer.parseInt(radius) > MAX_RADIUS) {
            player.sendMessage(ChatColor.RED + "The radius goes from 1 to " + MAX_RADIUS + ".");
        } else if (zones.containsKey(name)) {
            player.sendMessage(ChatColor.RED + "There already is a zone called " + name + ".");
        } else {
            Location place = player.getLocation();
            zones.put(name, new Zone(place.getWorld().getUID(), place.getBlockX(), place.getBlockZ(),
                    Integer.parseInt(radius), new TreeSet<>()));
            save(name);
            player.sendMessage(ChatColor.GREEN + "Fights, building and monsters are forbidden here now.");
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        Object attacker = event.getDamager() instanceof Projectile projectile ? projectile.getShooter()
                : event.getDamager();
        if (event.getEntity() instanceof Player victim && attacker instanceof Player player && !player.equals(victim)
                && (isForbidden(victim.getLocation(), "pvp") || isForbidden(player.getLocation(), "pvp"))) {
            event.setCancelled(true);
        }
    }

    private void checkBuilding(Player player, Location place, Cancellable event) {
        if (!player.hasPermission("safezones.build") && isForbidden(place, "build")) {
            event.setCancelled(true);
            player.sendMessage(ChatColor.RED + "You cannot build here.");
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        checkBuilding(event.getPlayer(), event.getBlock().getLocation(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        checkBuilding(event.getPlayer(), event.getBlock().getLocation(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onEmptyBucket(PlayerBucketEmptyEvent event) {
        checkBuilding(event.getPlayer(), event.getBlock().getLocation(), event);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onFillBucket(PlayerBucketFillEvent event) {
        checkBuilding(event.getPlayer(), event.getBlock().getLocation(), event);
    }

    @EventHandler(ignoreCancelled = true)
    public void onExplosion(EntityExplodeEvent event) {
        event.blockList().removeIf(block -> isForbidden(block.getLocation(), "build"));
    }

    /** Beds in the Nether. */
    @EventHandler(ignoreCancelled = true)
    public void onBlockExplosion(BlockExplodeEvent event) {
        event.blockList().removeIf(block -> isForbidden(block.getLocation(), "build"));
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPicture(HangingBreakByEntityEvent event) {
        if (event.getRemover() instanceof Player player) {
            checkBuilding(player, event.getEntity().getLocation(), event);
        } else if (isForbidden(event.getEntity().getLocation(), "build")) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onStep(PlayerInteractEvent event) {
        if (event.getAction() == Action.PHYSICAL && event.getClickedBlock() != null
                && event.getClickedBlock().getType() == Material.FARMLAND) {
            checkBuilding(event.getPlayer(), event.getClickedBlock().getLocation(), event);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onSpawn(CreatureSpawnEvent event) {
        if (event.getEntity() instanceof Monster && event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.NATURAL
                && isForbidden(event.getLocation(), "monsters")) {
            event.setCancelled(true);
        }
    }
}
