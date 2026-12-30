package com.leontab.biomehunt;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BiomeHuntPlugin extends JavaPlugin {

    private DataFile data;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "biomes.yml");
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (Player player : getServer().getOnlinePlayers()) {
                if (player.getGameMode() != GameMode.SPECTATOR) {
                    visit(player, player.getLocation().getBlock().getBiome().getKey().getKey());
                }
            }
        }, 60, 60);
    }

    void visit(Player player, String biome) {
        String path = player.getUniqueId() + ".biomes";
        List<String> found = data.yaml.getStringList(path);
        if (found.contains(biome)) {
            return;
        }
        found.add(biome);
        data.yaml.set(path, found);
        data.yaml.set(player.getUniqueId() + ".name", player.getName());
        data.save();
        player.giveExp(Math.max(0, getConfig().getInt("experience", 30)));
        player.sendMessage(ChatColor.AQUA + "New biome: " + biome.replace('_', ' ') + " (" + found.size() + ")");
        player.playSound(player.getLocation(), Sound.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1, 1);
        if (found.size() % Math.max(1, getConfig().getInt("every", 10)) == 0) {
            Diamonds.give(player, Math.max(0, getConfig().getInt("diamonds", 3)));
            Bukkit.broadcastMessage(ChatColor.GOLD + player.getName() + " has found " + found.size() + " biomes!");
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            List<String> found = data.yaml.getStringList(player.getUniqueId() + ".biomes");
            player.sendMessage(ChatColor.AQUA + "Your biomes (" + found.size() + "): " + ChatColor.WHITE
                    + String.join(", ", found).replace('_', ' '));
        }
        List<String> ids = new ArrayList<>(data.yaml.getKeys(false));
        ids.sort(Comparator.comparingInt((String id) -> -data.yaml.getStringList(id + ".biomes").size()));
        for (int i = 0; i < Math.min(5, ids.size()); i++) {
            sender.sendMessage(ChatColor.YELLOW + "" + (i + 1) + ". " + data.yaml.getString(ids.get(i) + ".name") + ": "
                    + data.yaml.getStringList(ids.get(i) + ".biomes").size());
        }
        return true;
    }
}
