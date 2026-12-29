package com.leontab.clans;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class ClansPlugin extends JavaPlugin implements Listener {

    private static final long INVITE_MILLIS = 5 * 60_000;

    private record Invite(UUID player, String clan) {
    }

    private final Map<String, Clan> clans = new TreeMap<>(); // The key is the name in small letters
    // Which clan a player is in. Also read by the chat, which runs outside the main thread.
    private final Map<UUID, Clan> clanOf = new ConcurrentHashMap<>();
    private final Map<Invite, Long> invites = new HashMap<>(); // The value is the time when it ends
    private int maxMembers;
    private boolean friendlyFire;
    private boolean showInChat;
    private File dataFile;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maxMembers = Math.max(1, getConfig().getInt("max-members", 10));
        friendlyFire = getConfig().getBoolean("friendly-fire");
        showInChat = getConfig().getBoolean("show-in-chat", true);
        dataFile = new File(getDataFolder(), "clans.yml");
        load();
        getServer().getPluginManager().registerEvents(this, this);
    }

    Clan getClan(Player player) {
        return clanOf.get(player.getUniqueId());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use clans.");
            return true;
        }
        if (args.length == 0) {
            return false;
        }
        if (command.getName().equals("clanchat")) {
            chat(player, String.join(" ", args));
            return true;
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        if (args.length == 1) {
            switch (action) {
                case "leave" -> leave(player);
                case "disband" -> disband(player);
                case "info" -> showInfo(player, getClan(player));
                default -> {
                    return false;
                }
            }
            return true;
        }
        if (args.length != 2) {
            return false;
        }
        switch (action) {
            case "create" -> create(player, args[1]);
            case "invite" -> invite(player, args[1]);
            case "join" -> join(player, args[1]);
            case "kick" -> kick(player, args[1]);
            case "info" -> showInfo(player, clans.get(args[1].toLowerCase(Locale.ROOT)));
            default -> {
                return false;
            }
        }
        return true;
    }

    private static void refuse(Player player, String reason) {
        player.sendMessage(ChatColor.RED + reason);
    }

    private void create(Player player, String name) {
        if (getClan(player) != null) {
            refuse(player, "You already are in a clan.");
        } else if (!name.matches("[A-Za-z0-9]{2,10}")) {
            refuse(player, "A name has 2 to 10 letters and digits.");
        } else if (clans.containsKey(name.toLowerCase(Locale.ROOT))) {
            refuse(player, "This clan already exists.");
        } else {
            Clan clan = new Clan(name, player.getUniqueId());
            clans.put(name.toLowerCase(Locale.ROOT), clan);
            clanOf.put(player.getUniqueId(), clan);
            save();
            Bukkit.broadcastMessage(ChatColor.AQUA + player.getName() + " founded the clan " + clan.name + "!");
        }
    }

    /** Returns the clan that this player leads. Otherwise it tells them and returns null. */
    private Clan requireLeader(Player player) {
        Clan clan = getClan(player);
        if (clan == null || !clan.leader.equals(player.getUniqueId())) {
            refuse(player, "Only the leader of a clan can do this.");
            return null;
        }
        return clan;
    }

    private void invite(Player player, String name) {
        Clan clan = requireLeader(player);
        if (clan == null) {
            return;
        }
        Player guest = Bukkit.getPlayerExact(name);
        if (guest == null) {
            refuse(player, name + " is not online.");
        } else if (getClan(guest) != null) {
            refuse(player, guest.getName() + " already is in a clan.");
        } else {
            invites.put(new Invite(guest.getUniqueId(), clan.name), System.currentTimeMillis() + INVITE_MILLIS);
            player.sendMessage(ChatColor.GREEN + "You invited " + guest.getName() + ".");
            guest.sendMessage(ChatColor.AQUA + player.getName() + " invites you to the clan " + clan.name
                    + ". Accept with /clan join " + clan.name + ".");
        }
    }

    private void join(Player player, String name) {
        Clan clan = clans.get(name.toLowerCase(Locale.ROOT));
        invites.values().removeIf(end -> end < System.currentTimeMillis());
        if (getClan(player) != null) {
            refuse(player, "You already are in a clan.");
        } else if (clan == null || !invites.containsKey(new Invite(player.getUniqueId(), clan.name))) {
            refuse(player, "You have no invitation from this clan.");
        } else if (clan.members.size() >= maxMembers) {
            refuse(player, "This clan is full.");
        } else {
            invites.keySet().removeIf(invite -> invite.player().equals(player.getUniqueId()));
            clan.members.add(player.getUniqueId());
            clanOf.put(player.getUniqueId(), clan);
            save();
            tell(clan, player.getName() + " joined the clan.");
        }
    }

    private void leave(Player player) {
        Clan clan = getClan(player);
        if (clan == null) {
            refuse(player, "You are in no clan.");
        } else if (clan.leader.equals(player.getUniqueId())) {
            refuse(player, "You are the leader. Use /clan disband to delete the clan.");
        } else {
            tell(clan, player.getName() + " left the clan.");
            remove(clan, player.getUniqueId());
        }
    }

    private void kick(Player player, String name) {
        Clan clan = requireLeader(player);
        if (clan == null) {
            return;
        }
        for (UUID id : clan.members) {
            if (name.equalsIgnoreCase(nameOf(id)) && !id.equals(clan.leader)) {
                tell(clan, nameOf(id) + " was removed from the clan.");
                remove(clan, id);
                return;
            }
        }
        refuse(player, "No other member is called " + name + ".");
    }

    private void remove(Clan clan, UUID member) {
        clan.members.remove(member);
        clanOf.remove(member);
        save();
    }

    private void disband(Player player) {
        Clan clan = requireLeader(player);
        if (clan == null) {
            return;
        }
        clans.remove(clan.name.toLowerCase(Locale.ROOT));
        clan.members.forEach(clanOf::remove);
        // Otherwise a new clan with the same name would inherit them
        invites.keySet().removeIf(invite -> invite.clan().equals(clan.name));
        save();
        Bukkit.broadcastMessage(ChatColor.AQUA + "The clan " + clan.name + " no longer exists.");
    }

    private void showInfo(Player player, Clan clan) {
        if (clan == null) {
            refuse(player, "There is no such clan.");
            return;
        }
        List<String> names = clan.members.stream().map(ClansPlugin::nameOf).toList();
        player.sendMessage(ChatColor.AQUA + clan.name + ChatColor.WHITE + " (" + names.size() + " of " + maxMembers
                + "): " + String.join(", ", names));
        player.sendMessage(ChatColor.AQUA + "Leader: " + ChatColor.WHITE + nameOf(clan.leader));
    }

    private static String nameOf(UUID id) {
        OfflinePlayer player = Bukkit.getOfflinePlayer(id);
        return player.getName() == null ? "unknown" : player.getName();
    }

    private static void tell(Clan clan, String message) {
        for (UUID id : clan.members) {
            Player member = Bukkit.getPlayer(id);
            if (member != null) {
                member.sendMessage(ChatColor.AQUA + "[" + clan.name + "] " + ChatColor.WHITE + message);
            }
        }
    }

    private void chat(Player player, String message) {
        Clan clan = getClan(player);
        if (clan == null) {
            refuse(player, "You are in no clan.");
        } else {
            tell(clan, player.getName() + ": " + message);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        Clan clan = getClan(event.getPlayer());
        if (showInChat && clan != null) {
            event.setFormat(ChatColor.AQUA + "[" + clan.name + "] " + ChatColor.RESET + event.getFormat());
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (friendlyFire || !(event.getEntity() instanceof Player victim)) {
            return;
        }
        Entity attacker = event.getDamager();
        if (attacker instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            attacker = shooter;
        }
        if (attacker instanceof Player player && !player.equals(victim) && getClan(player) != null
                && getClan(player) == getClan(victim)) {
            event.setCancelled(true);
        }
    }

    private void load() {
        clans.clear();
        clanOf.clear();
        YamlConfiguration data = read(dataFile);
        for (String name : data.getKeys(false)) {
            ConfigurationSection section = data.getConfigurationSection(name);
            Clan clan = new Clan(name, UUID.fromString(section.getString("leader")));
            section.getStringList("members").forEach(id -> clan.members.add(UUID.fromString(id)));
            clans.put(name.toLowerCase(Locale.ROOT), clan);
            clan.members.forEach(id -> clanOf.put(id, clan));
        }
    }

    private void save() {
        YamlConfiguration data = new YamlConfiguration();
        for (Clan clan : clans.values()) {
            data.set(clan.name + ".leader", clan.leader.toString());
            data.set(clan.name + ".members", clan.members.stream().map(UUID::toString).toList());
        }
        try {
            data.save(dataFile);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save " + dataFile, e);
        }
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
