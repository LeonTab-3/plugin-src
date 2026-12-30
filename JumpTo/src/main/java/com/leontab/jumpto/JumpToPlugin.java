package com.leontab.jumpto;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class JumpToPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            int distance = Math.max(5, Math.min(300, getConfig().getInt("distance", 150)));
            jump(player, player.getTargetBlockExact(distance));
        } else {
            sender.sendMessage("Only players can jump.");
        }
        return true;
    }

    void jump(Player player, Block block) {
        if (block == null) {
            player.sendMessage(ChatColor.RED + "There is no block in this direction.");
            return;
        }
        // The first place above with room for a whole player
        Block feet = block.getRelative(BlockFace.UP);
        int top = block.getWorld().getMaxHeight();
        while (feet.getY() < top - 1 && (feet.getType().isSolid()
                || feet.getRelative(BlockFace.UP).getType().isSolid())) {
            feet = feet.getRelative(BlockFace.UP);
        }
        Location place = feet.getLocation().add(0.5, 0, 0.5);
        place.setYaw(player.getLocation().getYaw());
        place.setPitch(player.getLocation().getPitch());
        player.setFallDistance(0);
        player.teleport(place);
        player.playSound(place, Sound.ENTITY_ENDERMAN_TELEPORT, 0.5f, 1);
    }
}
