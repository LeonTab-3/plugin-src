package com.leontab.seasons;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.data.Ageable;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.block.BlockGrowEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public class SeasonsPlugin extends JavaPlugin implements Listener {

    enum Season {
        SPRING(ChatColor.GREEN), SUMMER(ChatColor.YELLOW), AUTUMN(ChatColor.GOLD), WINTER(ChatColor.AQUA);

        private final ChatColor color;

        Season(ChatColor color) {
            this.color = color;
        }
    }

    private Season last;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> {
            Season now = seasonAt(Bukkit.getWorlds().get(0).getFullTime());
            if (last != null && last != now) {
                Bukkit.broadcastMessage(now.color + "It is " + now.name().toLowerCase(Locale.ROOT) + " now.");
            }
            last = now;
        }, 100, 100);
    }

    private int days() {
        return Math.max(1, getConfig().getInt("days", 10));
    }

    Season seasonAt(long fullTime) {
        return Season.values()[(int) (fullTime / 24_000 / days() % 4)];
    }

    private static boolean isPlant(Material type) {
        return Tag.CROPS.isTagged(type) || type == Material.SUGAR_CANE || type == Material.CACTUS
                || type == Material.NETHER_WART;
    }

    @EventHandler(ignoreCancelled = true)
    public void onGrow(BlockGrowEvent event) {
        Season season = seasonAt(event.getBlock().getWorld().getFullTime());
        boolean chance = ThreadLocalRandom.current().nextBoolean();
        if (season == Season.WINTER && chance && event.getBlock().getWorld().getEnvironment()
                == World.Environment.NORMAL) {
            event.setCancelled(true);
        } else if (season == Season.SPRING && chance && event.getNewState().getBlockData() instanceof Ageable crop
                && crop.getAge() < crop.getMaximumAge()) {
            crop.setAge(crop.getAge() + 1);
            event.getNewState().setBlockData(crop);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onWeather(WeatherChangeEvent event) {
        if (event.toWeatherState() && seasonAt(event.getWorld().getFullTime()) == Season.SUMMER
                && ThreadLocalRandom.current().nextInt(4) > 0) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHarvest(BlockDropItemEvent event) {
        if (seasonAt(event.getBlock().getWorld().getFullTime()) != Season.AUTUMN
                || !isPlant(event.getBlockState().getType())
                || !(event.getBlockState().getBlockData() instanceof Ageable crop)
                || crop.getAge() < crop.getMaximumAge()) {
            return;
        }
        for (Item item : event.getItems()) {
            ItemStack stack = item.getItemStack();
            stack.setAmount(Math.min(stack.getMaxStackSize(), stack.getAmount() + 1));
            item.setItemStack(stack);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        long time = Bukkit.getWorlds().get(0).getFullTime();
        Season season = seasonAt(time);
        sender.sendMessage(season.color + "It is " + season.name().toLowerCase(Locale.ROOT) + ". The next season "
                + "comes in " + (days() - time / 24_000 % days()) + " days.");
        return true;
    }
}
