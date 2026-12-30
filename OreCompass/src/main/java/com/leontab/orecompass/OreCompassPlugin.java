package com.leontab.orecompass;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class OreCompassPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, Integer> chosen = new HashMap<>();
    private SpecialItem compass;
    private Cooldown cooldown;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        cooldown = new Cooldown(getConfig().getDouble("cooldown", 5));
        compass = new SpecialItem(this, "orecompass", Material.COMPASS, "Ore compass", "Sneak and click to choose",
                "Click to search").craftedFrom(1, " D ", "ICI", "   ", Map.of('D', Material.DIAMOND, 'I',
                Material.RAW_IRON, 'C', Material.COMPASS));
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return compass.give(sender, args);
    }

    /** Returns the nearest block, or null. */
    static Block find(Block middle, String ore, int radius) {
        Block best = null;
        double distance = Double.MAX_VALUE;
        World world = middle.getWorld();
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                for (int y = Math.max(-radius, world.getMinHeight() - middle.getY());
                        y <= Math.min(radius, world.getMaxHeight() - 1 - middle.getY()); y++) {
                    double here = x * x + y * y + z * z;
                    if (here < distance) {
                        String type = middle.getRelative(x, y, z).getType().name();
                        if (type.equals(ore) || type.equals("DEEPSLATE_" + ore)) {
                            best = middle.getRelative(x, y, z);
                            distance = here;
                        }
                    }
                }
            }
        }
        return best;
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        List<String> ores = getConfig().getStringList("ores");
        if (!event.getAction().name().startsWith("RIGHT_CLICK") || event.getHand() != EquipmentSlot.HAND
                || !compass.is(event.getItem()) || ores.isEmpty()) {
            return;
        }
        event.setCancelled(true);
        int number = chosen.getOrDefault(player.getUniqueId(), 0) % ores.size();
        if (player.isSneaking()) {
            number = (number + 1) % ores.size();
            chosen.put(player.getUniqueId(), number);
            player.sendMessage(ChatColor.AQUA + "You search " + nameOf(ores.get(number)) + " now.");
        } else if (cooldown.use(player)) {
            search(player, ores.get(number).toUpperCase(Locale.ROOT));
        }
    }

    private static String nameOf(String ore) {
        return ore.toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    void search(Player player, String ore) {
        int radius = Math.max(1, Math.min(16, getConfig().getInt("radius", 10)));
        Block found = find(player.getLocation().getBlock(), ore, radius);
        if (found == null) {
            player.sendMessage(ChatColor.YELLOW + "There is no " + nameOf(ore) + " within " + radius + " blocks.");
            return;
        }
        player.setCompassTarget(found.getLocation());
        int height = found.getY() - player.getLocation().getBlockY();
        player.sendMessage(ChatColor.GREEN + "The needle points to " + nameOf(ore) + ", "
                + (height == 0 ? "at your height." : Math.abs(height) + " blocks " + (height > 0 ? "higher."
                : "deeper.")));
    }
}
