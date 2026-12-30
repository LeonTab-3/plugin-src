package com.leontab.weatherbottles;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class WeatherBottlesPlugin extends JavaPlugin implements Listener {

    private final Map<String, SpecialItem> bottles = new LinkedHashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        add("sun", Material.SUNFLOWER, "Bottle of sun");
        add("rain", Material.WATER_BUCKET, "Bottle of rain");
        add("thunder", Material.LIGHTNING_ROD, "Bottle of thunder");
        getServer().getPluginManager().registerEvents(this, this);
    }

    private void add(String id, Material middle, String name) {
        bottles.put(id, new SpecialItem(this, id, Material.EXPERIENCE_BOTTLE, name, "Right-click to open")
                .craftedFrom(1, " E ", "GMG", "   ", Map.of('E', Material.EMERALD, 'G', Material.GLASS_BOTTLE, 'M',
                        middle)));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        SpecialItem bottle = args.length == 1 ? bottles.get(args[0].toLowerCase(Locale.ROOT)) : null;
        return bottle != null && bottle.give(sender, new String[0]);
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        if (!event.getAction().name().startsWith("RIGHT_CLICK")) {
            return;
        }
        bottles.forEach((id, bottle) -> {
            if (bottle.is(event.getItem())) {
                event.setCancelled(true);
                World world = event.getPlayer().getWorld();
                if (world.getEnvironment() != World.Environment.NORMAL) {
                    event.getPlayer().sendMessage(ChatColor.RED + "There is no weather here.");
                    return;
                }
                event.getItem().setAmount(event.getItem().getAmount() - 1);
                change(world, id);
                Bukkit.broadcastMessage(ChatColor.AQUA + event.getPlayer().getName() + " opened a bottle of " + id
                        + ".");
            }
        });
    }

    void change(World world, String weather) {
        int ticks = Math.max(1, Math.min(1000, getConfig().getInt("minutes", 10))) * 1200;
        world.setStorm(!weather.equals("sun"));
        world.setWeatherDuration(ticks);
        world.setThundering(weather.equals("thunder"));
        world.setThunderDuration(ticks);
    }
}
