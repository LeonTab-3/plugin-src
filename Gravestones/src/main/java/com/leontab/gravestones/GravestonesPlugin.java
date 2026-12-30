package com.leontab.gravestones;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Sign;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public class GravestonesPlugin extends JavaPlugin implements Listener {

    private DataFile data; // "graves.<world;x;y;z>": the time of the death

    @Override
    public void onEnable() {
        saveDefaultConfig();
        data = new DataFile(this, "graves.yml");
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> clean(System.currentTimeMillis()), 200, 72_000);
    }

    private static String id(Block block) {
        return block.getWorld().getUID() + ";" + block.getX() + ";" + block.getY() + ";" + block.getZ();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Block block = player.getLocation().getBlock();
        // Only where nothing is destroyed and the stone does not float
        if (block.getY() <= block.getWorld().getMinHeight() || !block.getType().isAir()
                || !block.getRelative(BlockFace.DOWN).getType().isSolid()) {
            return;
        }
        String cause = event.getDeathMessage() == null ? "died" : ChatColor.stripColor(event.getDeathMessage())
                .replace(player.getName(), "").trim();
        String text = "Here lies|" + player.getName() + "|" + LocalDate.now() + "|"
                + (cause.length() > 15 ? cause.substring(0, 14) + "." : cause);
        // One tick later, because DeathChest may want this place
        getServer().getScheduler().runTask(this, () -> build(block, text.split("\\|", 4)));
    }

    void build(Block block, String[] lines) {
        if (!block.getType().isAir()) {
            return;
        }
        block.setType(Material.OAK_SIGN);
        if (block.getState() instanceof Sign sign) {
            for (int line = 0; line < lines.length; line++) {
                sign.setLine(line, lines[line]);
            }
            sign.update();
        }
        data.yaml.set("graves." + id(block), System.currentTimeMillis());
        data.save();
    }

    void clean(long now) {
        ConfigurationSection graves = data.yaml.getConfigurationSection("graves");
        long limit = Math.max(1, getConfig().getInt("days", 7)) * 86_400_000L;
        for (String id : graves == null ? Set.<String>of() : Set.copyOf(graves.getKeys(false))) {
            if (now - graves.getLong(id) < limit) {
                continue;
            }
            String[] parts = id.split(";");
            World world = getServer().getWorld(UUID.fromString(parts[0]));
            if (world != null) {
                Block block = world.getBlockAt(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                        Integer.parseInt(parts[3]));
                if (block.getType() == Material.OAK_SIGN) {
                    block.setType(Material.AIR);
                }
            }
            graves.set(id, null);
        }
        data.save();
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        String path = "graves." + id(event.getBlock());
        if (!data.yaml.contains(path)) {
            return;
        }
        if (System.currentTimeMillis() - data.yaml.getLong(path) < 86_400_000L
                && event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(ChatColor.GRAY + "Show some respect. Come back tomorrow.");
        } else {
            event.setDropItems(false);
            data.yaml.set(path, null);
            data.save();
        }
    }
}
