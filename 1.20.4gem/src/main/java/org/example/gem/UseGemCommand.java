package org.example.gem;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class UseGemCommand implements CommandExecutor {

    private final GemPlugin plugin;
    private final GemListener gemListener;
    private final GemAbilities abilities;
    private final Map<UUID, Long> cooldownEnds = new HashMap<>();

    public UseGemCommand(GemPlugin plugin, GemListener gemListener, GemAbilities abilities) {
        this.plugin = plugin;
        this.gemListener = gemListener;
        this.abilities = abilities;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        Player player = (Player) sender;
        Gem gem = gemListener.getGem(player);

        if (gem == null) {
            player.sendMessage("You do not have a gem yet. Choose one with /gem.");
            return true;
        }
        if (player.isDead()) {
            return true;
        }

        long now = System.currentTimeMillis();
        long remaining = cooldownEnds.getOrDefault(player.getUniqueId(), 0L) - now;
        if (remaining > 0) {
            player.sendMessage("You can use your gem again in " + (remaining + 999) / 1000 + " seconds.");
            return true;
        }

        if (abilities.use(player, gem)) {
            cooldownEnds.values().removeIf(end -> end <= now); // Forget expired cooldowns
            long cooldown = Math.max(0, plugin.getConfig().getLong("ability-cooldown-seconds", 30)) * 1000;
            cooldownEnds.put(player.getUniqueId(), now + cooldown);
        }
        return true;
    }
}
