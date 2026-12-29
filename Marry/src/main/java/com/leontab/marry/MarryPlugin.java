package com.leontab.marry;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.projectiles.ProjectileSource;

import java.io.File;
import java.io.IOException;
import java.time.Clock;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class MarryPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, UUID> partners = new HashMap<>(); // Holds every couple in both directions
    private final Map<UUID, UUID> proposals = new HashMap<>(); // Who asked -> who was asked
    private final Map<UUID, Long> teleportReadyAt = new HashMap<>();
    private File dataFile;
    private boolean protectPartners;
    private long cooldownMillis;
    // The tests set this to later times
    Clock clock = Clock.systemUTC();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        protectPartners = getConfig().getBoolean("protect-partners", true);
        cooldownMillis = Math.max(0, getConfig().getLong("teleport-cooldown", 300)) * 1000;
        dataFile = new File(getDataFolder(), "couples.yml");
        YamlConfiguration data = read(dataFile);
        for (String key : data.getKeys(false)) {
            try {
                connect(UUID.fromString(key), UUID.fromString(data.getString(key, "")));
            } catch (IllegalArgumentException e) {
                getLogger().warning("Skipped a broken entry in couples.yml: " + key);
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    private void connect(UUID one, UUID two) {
        partners.put(one, two);
        partners.put(two, one);
    }

    private void save() {
        YamlConfiguration data = new YamlConfiguration();
        partners.forEach((one, two) -> {
            // Every couple only once
            if (one.compareTo(two) < 0) {
                data.set(one.toString(), two.toString());
            }
        });
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + dataFile, e);
        }
    }

    boolean areMarried(Player one, Player two) {
        return two.getUniqueId().equals(partners.get(one.getUniqueId()));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can marry.");
            return true;
        }
        switch (command.getName()) {
            case "marry" -> {
                if (args.length != 1) {
                    return false;
                }
                marry(player, args[0]);
            }
            case "divorce" -> divorce(player);
            default -> {
                if (args.length > 1 || args.length == 1 && !args[0].equalsIgnoreCase("tp")) {
                    return false;
                }
                visitPartner(player, args.length == 1);
            }
        }
        return true;
    }

    private void marry(Player player, String name) {
        Player other = Bukkit.getPlayerExact(name);
        if (other == null || !player.canSee(other)) {
            player.sendMessage(ChatColor.RED + name + " is not online.");
        } else if (other.equals(player)) {
            player.sendMessage(ChatColor.RED + "You cannot marry yourself.");
        } else if (partners.containsKey(player.getUniqueId())) {
            player.sendMessage(ChatColor.RED + "You already are married.");
        } else if (partners.containsKey(other.getUniqueId())) {
            player.sendMessage(ChatColor.RED + other.getName() + " already is married.");
        } else if (player.getUniqueId().equals(proposals.get(other.getUniqueId()))) {
            forgetProposals(player.getUniqueId());
            forgetProposals(other.getUniqueId());
            connect(player.getUniqueId(), other.getUniqueId());
            save();
            Bukkit.broadcastMessage(ChatColor.LIGHT_PURPLE + other.getName() + " and " + player.getName()
                    + " are married now!");
        } else {
            proposals.put(player.getUniqueId(), other.getUniqueId());
            player.sendMessage(ChatColor.LIGHT_PURPLE + "You asked " + other.getName() + " to marry you.");
            other.sendMessage(ChatColor.LIGHT_PURPLE + player.getName() + " wants to marry you! Say yes with /marry "
                    + player.getName());
        }
    }

    private void divorce(Player player) {
        UUID partner = partners.remove(player.getUniqueId());
        if (partner == null) {
            player.sendMessage(ChatColor.RED + "You are not married.");
            return;
        }
        partners.remove(partner);
        save();
        player.sendMessage(ChatColor.YELLOW + "You are not married anymore.");
        Player other = Bukkit.getPlayer(partner);
        if (other != null) {
            other.sendMessage(ChatColor.YELLOW + player.getName() + " ended your marriage.");
        }
    }

    private void visitPartner(Player player, boolean teleport) {
        UUID id = partners.get(player.getUniqueId());
        if (id == null) {
            player.sendMessage(ChatColor.RED + "You are not married.");
            return;
        }
        Player partner = Bukkit.getPlayer(id);
        if (!teleport) {
            OfflinePlayer known = Bukkit.getOfflinePlayer(id);
            player.sendMessage(ChatColor.LIGHT_PURPLE + "You are married to "
                    + (known.getName() == null ? "somebody" : known.getName()) + ".");
        } else if (partner == null || partner.isDead() || player.isDead()) {
            player.sendMessage(ChatColor.RED + "Your partner is not here.");
        } else {
            long left = teleportReadyAt.getOrDefault(player.getUniqueId(), 0L) - clock.millis();
            if (left > 0) {
                player.sendMessage(ChatColor.RED + "Wait " + (left + 999) / 1000 + " more seconds.");
            } else if (player.teleport(partner.getLocation())) {
                teleportReadyAt.put(player.getUniqueId(), clock.millis() + cooldownMillis);
                partner.sendMessage(ChatColor.LIGHT_PURPLE + player.getName() + " came to you.");
            }
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!protectPartners || !(event.getEntity() instanceof Player victim)) {
            return;
        }
        ProjectileSource shooter = event.getDamager() instanceof Projectile projectile ? projectile.getShooter() : null;
        if (event.getDamager() instanceof Player attacker && areMarried(attacker, victim)
                || shooter instanceof Player archer && areMarried(archer, victim)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        forgetProposals(event.getPlayer().getUniqueId());
    }

    /** Also the ones from others, so nobody can say yes to an old question later. */
    private void forgetProposals(UUID id) {
        proposals.remove(id);
        proposals.values().removeIf(id::equals);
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
