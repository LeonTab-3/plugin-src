package com.leontab.musicbox;

import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class MusicBoxPlugin extends JavaPlugin implements Listener {

    /** The pitch is -1 for a pause. */
    record Note(int halfSteps, int length) {
    }

    private static final String LETTERS = "c d ef g a b";

    private final Map<UUID, BukkitTask> playing = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Returns null if something is wrong. */
    static List<Note> parse(String text) {
        List<Note> notes = new ArrayList<>();
        for (String part : text.trim().split("\\s+")) {
            if (!part.matches("([a-gA-G]#?|-)[0-9]?")) {
                return null;
            }
            boolean hasLength = Character.isDigit(part.charAt(part.length() - 1));
            int length = hasLength ? Math.max(1, part.charAt(part.length() - 1) - '0') : 1;
            char letter = part.charAt(0);
            int steps = -1;
            if (letter != '-') {
                // The c is 6 half steps above the lowest note
                steps = 6 + LETTERS.indexOf(Character.toLowerCase(letter)) + (part.contains("#") ? 1 : 0)
                        + (Character.isUpperCase(letter) ? 12 : 0);
            }
            notes.add(new Note(steps, length));
        }
        return notes;
    }

    private boolean stop(Player player) {
        BukkitTask task = playing.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }
        return task != null;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can hear music.");
            return true;
        }
        ConfigurationSection songs = getConfig().getConfigurationSection("songs");
        Set<String> names = songs == null ? Set.of() : songs.getKeys(false);
        if (args.length == 0) {
            player.sendMessage(ChatColor.GOLD + "Songs: " + ChatColor.WHITE + String.join(", ", names));
        } else if (args.length > 1) {
            return false;
        } else if (args[0].equalsIgnoreCase("stop")) {
            player.sendMessage(stop(player) ? ChatColor.YELLOW + "Silence." : ChatColor.RED + "Nothing is playing.");
        } else if (!names.contains(args[0].toLowerCase(Locale.ROOT))) {
            player.sendMessage(ChatColor.RED + "There is no song called " + args[0] + ".");
        } else {
            List<Note> notes = parse(songs.getString(args[0].toLowerCase(Locale.ROOT), ""));
            if (notes == null) {
                player.sendMessage(ChatColor.RED + "This song has a mistake in the config.yml.");
                return true;
            }
            stop(player);
            player.sendMessage(ChatColor.GREEN + "Now playing: " + args[0]);
            play(player, notes, 0);
        }
        return true;
    }

    private void play(Player player, List<Note> notes, int number) {
        if (number >= notes.size()) {
            playing.remove(player.getUniqueId());
            return;
        }
        Note note = notes.get(number);
        if (note.halfSteps >= 0) {
            float pitch = (float) Math.min(2, Math.pow(2, (note.halfSteps - 12) / 12.0));
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HARP, 1, pitch);
        }
        int speed = Math.max(1, Math.min(40, getConfig().getInt("speed", 6)));
        playing.put(player.getUniqueId(), getServer().getScheduler().runTaskLater(this,
                () -> play(player, notes, number + 1), (long) note.length * speed));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        ConfigurationSection songs = getConfig().getConfigurationSection("songs");
        return args.length != 1 || songs == null ? List.of() : songs.getKeys(false).stream()
                .filter(name -> name.startsWith(args[0].toLowerCase(Locale.ROOT))).toList();
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        stop(event.getPlayer());
    }
}
