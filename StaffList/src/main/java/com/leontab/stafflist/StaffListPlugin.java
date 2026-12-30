package com.leontab.stafflist;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StaffListPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
    }

    String role(Player player) {
        for (String role : getConfig().getStringList("roles")) {
            // Operators have every permission, so only what somebody set counts
            String permission = "stafflist.role." + role.toLowerCase(Locale.ROOT);
            if (player.isPermissionSet(permission) && player.hasPermission(permission)) {
                return role;
            }
        }
        return getConfig().getString("other", "team");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Map<String, List<String>> team = new LinkedHashMap<>();
        getConfig().getStringList("roles").forEach(role -> team.put(role, new ArrayList<>()));
        for (Player player : getServer().getOnlinePlayers()) {
            boolean isVisible = !(sender instanceof Player watcher) || watcher.equals(player) || watcher.canSee(player);
            if (isVisible && (player.isOp() || player.hasPermission("stafflist.member"))) {
                team.computeIfAbsent(role(player), role -> new ArrayList<>()).add(player.getName());
            }
        }
        team.values().removeIf(List::isEmpty);
        sender.sendMessage(ChatColor.GOLD + (team.isEmpty() ? "No team member is online."
                : "The team that is online:"));
        team.forEach((role, names) -> {
            names.sort(String.CASE_INSENSITIVE_ORDER);
            sender.sendMessage(ChatColor.YELLOW + role + ": " + ChatColor.WHITE + String.join(", ", names));
        });
        return true;
    }
}
