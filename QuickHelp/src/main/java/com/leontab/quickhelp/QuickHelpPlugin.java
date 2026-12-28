package com.leontab.quickhelp;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class QuickHelpPlugin extends JavaPlugin {

    private static final int NIGHT_VISION_TICKS = 100_000_000; // 57 days without a break

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        boolean forOthers = command.getName().equals("heal") || command.getName().equals("feed");
        if (args.length > (forOthers ? 1 : 0)) {
            return false;
        }
        Player target;
        if (args.length == 1) {
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                sender.sendMessage(ChatColor.RED + args[0] + " is not online.");
                return true;
            }
        } else if (sender instanceof Player player) {
            target = player;
        } else {
            sender.sendMessage("Name a player, for example: /heal Steve");
            return true;
        }
        if (target.isDead()) {
            sender.sendMessage(ChatColor.RED + target.getName() + " is dead.");
            return true;
        }
        switch (command.getName()) {
            case "heal" -> {
                target.setHealth(target.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
                target.setFireTicks(0);
                feed(target);
                tell(sender, target, "healed");
            }
            case "feed" -> {
                feed(target);
                tell(sender, target, "fed");
            }
            case "repair" -> repair(target);
            default -> toggleNightVision(target);
        }
        return true;
    }

    private static void feed(Player player) {
        player.setFoodLevel(20);
        player.setSaturation(10);
    }

    private static void tell(CommandSender sender, Player target, String what) {
        target.sendMessage(ChatColor.GREEN + "You were " + what + ".");
        if (!sender.equals(target)) {
            sender.sendMessage(ChatColor.GREEN + target.getName() + " was " + what + ".");
        }
    }

    private static void repair(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType().isAir() || !(item.getItemMeta() instanceof Damageable meta) || !meta.hasDamage()) {
            player.sendMessage(ChatColor.RED + "Hold a damaged item in your hand.");
            return;
        }
        meta.setDamage(0);
        item.setItemMeta(meta);
        player.getInventory().setItemInMainHand(item);
        player.sendMessage(ChatColor.GREEN + "Your item is like new.");
    }

    private static void toggleNightVision(Player player) {
        if (player.hasPotionEffect(PotionEffectType.NIGHT_VISION)) {
            player.removePotionEffect(PotionEffectType.NIGHT_VISION);
            player.sendMessage(ChatColor.YELLOW + "Night vision is off.");
        } else {
            player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION,
                    NIGHT_VISION_TICKS, 0, false, false));
            player.sendMessage(ChatColor.GREEN + "Night vision is on.");
        }
    }
}
