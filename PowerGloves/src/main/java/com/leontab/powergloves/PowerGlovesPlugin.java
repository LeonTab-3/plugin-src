package com.leontab.powergloves;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.Map;

public class PowerGlovesPlugin extends JavaPlugin implements Listener {

    private static final BlockFace[] SIDES = {BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST};
    private static final double CLOSE = 0.35;

    private SpecialItem gloves;

    @Override
    public void onEnable() {
        gloves = new SpecialItem(this, "gloves", Material.LEATHER, "Climbing gloves",
                "Hold them in your second hand", "and walk against a wall").craftedFrom(1, "LLL", "SES", "   ",
                Map.of('L', Material.LEATHER, 'S', Material.SLIME_BALL, 'E', Material.SPIDER_EYE));
        getServer().getScheduler().runTaskTimer(this, () -> Bukkit.getOnlinePlayers().forEach(this::climb), 2, 2);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return gloves.give(sender, args);
    }

    /** Returns true if the player touches a wall and looks at it. */
    static boolean isAtWall(Location place) {
        Vector ahead = place.getDirection().setY(0);
        for (BlockFace side : SIDES) {
            Location next = place.clone().add(side.getModX() * CLOSE, 0.2, side.getModZ() * CLOSE);
            boolean looksThere = ahead.dot(side.getDirection()) > 0.4;
            if (looksThere && next.getBlock().getType().isSolid()) {
                return true;
            }
        }
        return false;
    }

    private void climb(Player player) {
        if (!gloves.is(player.getInventory().getItemInOffHand()) || player.isFlying() || player.isGliding()
                || player.isInsideVehicle() || !isAtWall(player.getLocation())) {
            return;
        }
        Vector speed = player.getVelocity();
        player.setVelocity(speed.setY(player.isSneaking() ? 0.04 : 0.25));
        player.setFallDistance(0);
    }
}
