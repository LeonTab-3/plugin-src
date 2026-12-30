package com.leontab.jokes;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public class JokesPlugin extends JavaPlugin {

    private DataFile data; // "jokes.<number>.text|by|likes"
    private final Cooldown cooldown = new Cooldown(15);
    private String last; // The number of the joke that was told last

    @Override
    public void onEnable() {
        data = new DataFile(this, "jokes.yml");
        if (!data.yaml.contains("next")) {
            data.yaml.set("next", 1);
            add("Why do creepers never win at hide and seek? Tsssss.", "Server");
            add("What is a skeleton's favorite instrument? The trom-bone.", "Server");
            add("Why did the pig go to the Nether? It heard they already had bacon.", "Server");
            add("How does Steve stay in shape? He runs around the block.", "Server");
        }
    }

    private int add(String text, String by) {
        int number = data.yaml.getInt("next", 1);
        data.yaml.set("next", number + 1);
        data.yaml.set("jokes." + number + ".text", text);
        data.yaml.set("jokes." + number + ".by", by);
        data.save();
        return number;
    }

    private List<String> numbers() {
        ConfigurationSection jokes = data.yaml.getConfigurationSection("jokes");
        return jokes == null ? List.of() : new ArrayList<>(jokes.getKeys(false));
    }

    private int likes(String number) {
        return data.yaml.getStringList("jokes." + number + ".likes").size();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("The console has no humor.");
            return true;
        }
        String action = args.length == 0 ? "tell" : args[0].toLowerCase(Locale.ROOT);
        if (action.equals("tell") && args.length == 0) {
            tell(player);
        } else if (action.equals("add") && args.length > 2) {
            int number = add(String.join(" ", Arrays.copyOfRange(args, 1, args.length)), player.getName());
            player.sendMessage(ChatColor.GREEN + "Your joke has the number " + number + ".");
        } else if (action.equals("like") && args.length == 1) {
            like(player);
        } else if (action.equals("top") && args.length == 1) {
            player.sendMessage(ChatColor.GOLD + "The best jokes:");
            numbers().stream().sorted(Comparator.comparingInt(this::likes).reversed()).limit(5)
                    .forEach(number -> player.sendMessage(ChatColor.YELLOW + "" + likes(number) + "x " + ChatColor.WHITE
                            + data.yaml.getString("jokes." + number + ".text")));
        } else if (action.equals("remove") && args.length == 2 && player.hasPermission("jokes.remove")) {
            boolean exists = numbers().contains(args[1]);
            if (exists) {
                data.yaml.set("jokes." + args[1], null);
                data.save();
            }
            player.sendMessage(exists ? ChatColor.YELLOW + "The joke is gone."
                    : ChatColor.RED + "There is no joke with this number.");
        } else {
            return false;
        }
        return true;
    }

    private void tell(Player player) {
        List<String> numbers = numbers();
        if (numbers.isEmpty()) {
            player.sendMessage(ChatColor.RED + "Nobody knows a joke. Add one!");
        } else if (cooldown.use(player)) {
            last = numbers.get(ThreadLocalRandom.current().nextInt(numbers.size()));
            getServer().broadcastMessage(ChatColor.GOLD + "[#" + last + "] " + ChatColor.WHITE
                    + data.yaml.getString("jokes." + last + ".text") + ChatColor.GRAY + " (by "
                    + data.yaml.getString("jokes." + last + ".by") + ", like it with /joke like)");
        }
    }

    private void like(Player player) {
        if (last == null || !numbers().contains(last)) {
            player.sendMessage(ChatColor.RED + "Nobody has told a joke.");
            return;
        }
        List<String> likes = data.yaml.getStringList("jokes." + last + ".likes");
        if (likes.contains(player.getUniqueId().toString())) {
            player.sendMessage(ChatColor.YELLOW + "You already like this joke.");
        } else {
            likes.add(player.getUniqueId().toString());
            data.yaml.set("jokes." + last + ".likes", likes);
            data.save();
            player.sendMessage(ChatColor.GREEN + "You like joke #" + last + ".");
        }
    }
}
