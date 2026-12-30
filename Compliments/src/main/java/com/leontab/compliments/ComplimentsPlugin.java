package com.leontab.compliments;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class ComplimentsPlugin extends JavaPlugin {

    private Cooldown cooldown;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        cooldown = new Cooldown(getConfig().getDouble("wait", 10) * 60);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can be this nice.");
            return true;
        }
        if (args.length != 1) {
            return false;
        }
        Player other = Bukkit.getPlayerExact(args[0]);
        List<String> texts = getConfig().getStringList("compliments");
        if (other == null || !player.canSee(other)) {
            player.sendMessage(ChatColor.RED + args[0] + " is not online.");
        } else if (other.equals(player)) {
            player.sendMessage(ChatColor.YELLOW + "You are great. But say it to somebody else.");
        } else if (!texts.isEmpty() && cooldown.use(player)) {
            String text = texts.get(ThreadLocalRandom.current().nextInt(texts.size()));
            getServer().broadcastMessage(ChatColor.LIGHT_PURPLE + "❤ " + player.getName() + ": " + ChatColor.WHITE
                    + text.replace("%player%", other.getName()));
            for (Player happy : List.of(player, other)) {
                happy.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 200, 0));
            }
        }
        return true;
    }
}
