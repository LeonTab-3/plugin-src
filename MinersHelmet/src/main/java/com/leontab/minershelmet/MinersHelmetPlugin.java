package com.leontab.minershelmet;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class MinersHelmetPlugin extends JavaPlugin {

    private SpecialItem helmet;
    final Map<UUID, Block> lights = new HashMap<>(); // Where the light of a player is now

    @Override
    public void onEnable() {
        helmet = new SpecialItem(this, "minershelmet", Material.IRON_HELMET, "Miner's helmet", "Light wherever you go")
                .craftedFrom(1, " L ", " H ", "   ", Map.of('L', Material.LANTERN, 'H', Material.IRON_HELMET));
        getServer().getScheduler().runTaskTimer(this, this::tick, 4, 4);
    }

    @Override
    public void onDisable() {
        lights.values().forEach(MinersHelmetPlugin::turnOff);
        lights.clear();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return helmet.give(sender, args);
    }

    private static void turnOff(Block block) {
        if (block.getType() == Material.LIGHT) {
            block.setType(Material.AIR);
        }
    }

    private void tick() {
        for (UUID id : Set.copyOf(lights.keySet())) {
            Player player = getServer().getPlayer(id);
            Block light = lights.get(id);
            if (player == null || !helmet.is(player.getInventory().getHelmet())
                    || !player.getEyeLocation().getBlock().equals(light)) {
                turnOff(light);
                lights.remove(id);
            }
        }
        for (Player player : getServer().getOnlinePlayers()) {
            Block head = player.getEyeLocation().getBlock();
            // Water would flow away, so there is no lamp under water
            if (!lights.containsKey(player.getUniqueId()) && helmet.is(player.getInventory().getHelmet())
                    && (head.getType() == Material.AIR || head.getType() == Material.CAVE_AIR)) {
                head.setType(Material.LIGHT);
                lights.put(player.getUniqueId(), head);
            }
        }
    }
}
