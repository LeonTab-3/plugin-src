package com.leontab.biometitles;

import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Biome;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class BiomeTitlesPlugin extends JavaPlugin implements Listener {

    private Toggle toggle;
    private NamespacedKey key;
    private final Map<UUID, Biome> last = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        toggle = new Toggle(this, true);
        key = new NamespacedKey(this, "seen");
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> getServer().getOnlinePlayers().forEach(this::check), 40,
                40);
    }

    void check(Player player) {
        Biome biome = player.getLocation().getBlock().getBiome();
        if (biome == last.put(player.getUniqueId(), biome)) {
            return;
        }
        String id = biome.getKey().getKey();
        Set<String> seen = new LinkedHashSet<>(List.of(player.getPersistentDataContainer().getOrDefault(key,
                PersistentDataType.STRING, "").split(",")));
        seen.remove("");
        boolean isNew = seen.add(id);
        if (isNew) {
            player.getPersistentDataContainer().set(key, PersistentDataType.STRING, String.join(",", seen));
            player.giveExp(Math.max(0, getConfig().getInt("experience", 20)));
        }
        if (toggle.isOn(player)) {
            player.sendTitle((isNew ? ChatColor.GOLD : ChatColor.WHITE) + name(id),
                    isNew ? ChatColor.GRAY + "Biome number " + seen.size() : "", 10, 40, 10);
        }
    }

    /** "dark_forest" becomes "Dark Forest". */
    static String name(String id) {
        return Stream.of(id.split("_")).map(word -> word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1))
                .collect(Collectors.joining(" "));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        return toggle.run(sender, "The biome title");
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        last.remove(event.getPlayer().getUniqueId());
    }
}
