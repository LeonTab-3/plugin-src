package com.leontab.onesleep;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class OneSleepPlugin extends JavaPlugin implements Listener {

    private static final int DAY_TICKS = 24000;
    // As long as falling asleep takes without the plugin
    private static final long SLEEP_TICKS = 100;

    private final Set<UUID> skipping = new HashSet<>(); // Worlds in which somebody is falling asleep
    private double share;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        share = Math.max(0, Math.min(100, getConfig().getDouble("percent", 1))) / 100;
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSleep(PlayerBedEnterEvent event) {
        if (event.getBedEnterResult() != PlayerBedEnterEvent.BedEnterResult.OK) {
            return;
        }
        World world = event.getPlayer().getWorld();
        // The player lies in the bed only after this event
        getServer().getScheduler().runTask(this, () -> {
            if (!event.getPlayer().isSleeping()) {
                return;
            }
            int missing = neededIn(world) - sleepingIn(world);
            tell(world, ChatColor.YELLOW + event.getPlayer().getName() + " is sleeping."
                    + (missing > 0 ? " " + missing + " more needed." : ""));
            if (missing <= 0 && skipping.add(world.getUID())) {
                getServer().getScheduler().runTaskLater(this, () -> skipNight(world), SLEEP_TICKS);
            }
        });
    }

    private static List<Player> playersIn(World world) {
        return world.getPlayers().stream().filter(player -> player.getGameMode() != GameMode.SPECTATOR).toList();
    }

    private int neededIn(World world) {
        return Math.max(1, (int) Math.ceil(playersIn(world).size() * share));
    }

    private static int sleepingIn(World world) {
        return (int) playersIn(world).stream().filter(Player::isSleeping).count();
    }

    private void skipNight(World world) {
        skipping.remove(world.getUID());
        // Everyone may have left their beds again, or the server skipped the night by itself
        if (sleepingIn(world) < neededIn(world)) {
            return;
        }
        // Going forward to the next morning keeps the number of days right
        long time = world.getFullTime();
        world.setFullTime(time + DAY_TICKS - Math.floorMod(time, DAY_TICKS));
        world.setStorm(false);
        world.setThundering(false);
        tell(world, ChatColor.GOLD + "Good morning!");
    }

    private static void tell(World world, String message) {
        world.getPlayers().forEach(player -> player.sendMessage(message));
    }
}
