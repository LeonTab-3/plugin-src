package org.example.gem;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Locale;

public class GemCommand implements CommandExecutor {

    private final GemListener gemListener;

    public GemCommand(GemListener gemListener) {
        this.gemListener = gemListener;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        Player player = (Player) sender;

        if (gemListener.getGem(player) != null) {
            player.sendMessage("You have already chosen a gem! You cannot change it.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage("Choose a gem: Blade, Archer, Wind, Freeze, Lava");
            player.sendMessage("Use /gem <gemName> to choose your gem.");
            return true;
        }

        String gemName;
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "blade":
                gemName = "Blade Gem";
                break;
            case "archer":
                gemName = "Archer Gem";
                break;
            case "wind":
                gemName = "Wind Gem";
                break;
            case "freeze":
                gemName = "Freeze Gem";
                break;
            case "lava":
                gemName = "Lava Gem";
                break;
            default:
                player.sendMessage("Invalid gem name. Available options are: Blade, Archer, Wind, Freeze, Lava.");
                return true;
        }

        gemListener.saveGem(player, new Gem(gemName, 1));
        player.sendMessage("You have chosen the " + gemName + "! Use it with /usegem.");
        return true;
    }
}
