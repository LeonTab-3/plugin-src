package com.leontab.thirst;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ThirstPlugin extends JavaPlugin implements Listener {

    static final int FULL = 20;
    private static final int THIRSTY = 5;

    private NamespacedKey waterKey;
    // Seconds since the last lost drop. Hot seconds count twice.
    private final Map<UUID, Integer> elapsed = new HashMap<>();
    private int secondsPerDrop;
    private int seconds;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        waterKey = new NamespacedKey(this, "water");
        secondsPerDrop = Math.max(1, getConfig().getInt("seconds-per-drop", 60));
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::everySecond, 20, 20);
    }

    int waterOf(Player player) {
        return player.getPersistentDataContainer().getOrDefault(waterKey, PersistentDataType.INTEGER, FULL);
    }

    void setWater(Player player, int water) {
        player.getPersistentDataContainer().set(waterKey, PersistentDataType.INTEGER,
                Math.max(0, Math.min(FULL, water)));
    }

    private void everySecond() {
        seconds++;
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.isDead() || player.getGameMode() == GameMode.CREATIVE
                    || player.getGameMode() == GameMode.SPECTATOR) {
                continue;
            }
            int time = elapsed.merge(player.getUniqueId(), isHot(player.getLocation()) ? 2 : 1, Integer::sum);
            if (time >= secondsPerDrop) {
                elapsed.remove(player.getUniqueId());
                setWater(player, waterOf(player) - 1);
                if (waterOf(player) == THIRSTY) {
                    player.sendMessage(ChatColor.AQUA + "You are thirsty. Drink a bottle of water.");
                }
            }
            suffer(player);
        }
    }

    private static boolean isHot(Location location) {
        String biome = location.getBlock().getBiome().getKey().getKey();
        return location.getWorld().getEnvironment() == World.Environment.NETHER || biome.contains("desert")
                || biome.contains("badlands") || biome.contains("savanna");
    }

    private void suffer(Player player) {
        int water = waterOf(player);
        if (water > THIRSTY) {
            return;
        }
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(describe(water)));
        if (water == 0) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 60, 0, false, false));
            // Thirst alone never kills
            if (seconds % 5 == 0 && player.getHealth() > 2) {
                player.damage(1);
            }
        }
    }

    private static String describe(int water) {
        return ChatColor.AQUA + "Water: " + "|".repeat(water) + ChatColor.DARK_GRAY + "|".repeat(FULL - water);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDrink(PlayerItemConsumeEvent event) {
        String drink = switch (event.getItem().getType()) {
            case POTION -> "water"; // All potions are made of water
            case MILK_BUCKET, HONEY_BOTTLE -> "milk";
            case MUSHROOM_STEW, RABBIT_STEW, BEETROOT_SOUP, SUSPICIOUS_STEW -> "soup";
            default -> null;
        };
        if (drink != null) {
            Player player = event.getPlayer();
            setWater(player, waterOf(player) + Math.max(0, getConfig().getInt(drink)));
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(describe(waterOf(player))));
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        setWater(event.getPlayer(), FULL);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        elapsed.remove(event.getPlayer().getUniqueId());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player player) {
            player.sendMessage(describe(waterOf(player)));
        } else {
            sender.sendMessage("Only players get thirsty.");
        }
        return true;
    }
}
