package com.leontab.fastmodes;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;
import java.util.Map;

public class FastModesPlugin extends JavaPlugin {

    private static final Map<String, GameMode> MODES = Map.of("0", GameMode.SURVIVAL, "s", GameMode.SURVIVAL,
            "1", GameMode.CREATIVE, "c", GameMode.CREATIVE, "2", GameMode.ADVENTURE, "a", GameMode.ADVENTURE,
            "3", GameMode.SPECTATOR, "sp", GameMode.SPECTATOR);

    /** 1 is the normal speed and 10 the fastest that Minecraft allows. */
    static float speed(int number, float normal) {
        return normal + (1 - normal) * (number - 1) / 9;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            return false;
        }
        Player target = args.length == 2 && command.getName().equals("gm") ? Bukkit.getPlayerExact(args[1])
                : sender instanceof Player player ? player : null;
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "This player is not online.");
            return true;
        }
        String word = args[0].toLowerCase(Locale.ROOT);
        switch (command.getName()) {
            case "gm" -> {
                GameMode mode = MODES.get(word);
                if (mode == null) {
                    return false;
                }
                target.setGameMode(mode);
                sender.sendMessage(ChatColor.GREEN + target.getName() + " is in "
                        + mode.name().toLowerCase(Locale.ROOT) + " mode now.");
            }
            case "speed" -> {
                if (!word.matches("[1-9]|10")) {
                    return false;
                }
                int number = Integer.parseInt(word);
                if (target.isFlying()) {
                    target.setFlySpeed(speed(number, 0.1f));
                } else {
                    target.setWalkSpeed(speed(number, 0.2f));
                }
                target.sendMessage(ChatColor.GREEN + "Your speed is " + number + " while "
                        + (target.isFlying() ? "flying." : "walking."));
            }
            default -> {
                if (!word.equals("on") && !word.equals("off")) {
                    return false;
                }
                target.setInvulnerable(word.equals("on"));
                target.sendMessage(target.isInvulnerable() ? ChatColor.GREEN + "Nothing can hurt you now."
                        : ChatColor.YELLOW + "You can be hurt again.");
            }
        }
        return true;
    }
}
