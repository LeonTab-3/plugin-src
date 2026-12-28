package com.leontab.antigrief;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityInteractEvent;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AntiGriefPlugin extends JavaPlugin implements Listener {

    private final Set<String> protectedFrom = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        protectedFrom.clear();
        for (String name : List.of("creeper", "ghast", "wither", "tnt", "enderman", "fields", "pictures")) {
            if (getConfig().getBoolean("protect." + name)) {
                protectedFrom.add(name);
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** Names the setting for this mob or thing. Empty if there is none. */
    private static String settingOf(EntityType type) {
        // Compares names, because the one of TNT is different in newer versions
        return switch (type.name()) {
            case "CREEPER" -> "creeper";
            case "FIREBALL" -> "ghast";
            case "WITHER", "WITHER_SKULL" -> "wither";
            case "TNT", "PRIMED_TNT", "TNT_MINECART", "MINECART_TNT" -> "tnt";
            case "ENDERMAN" -> "enderman";
            default -> "";
        };
    }

    @EventHandler(ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        if (protectedFrom.contains(settingOf(event.getEntityType()))) {
            event.blockList().clear();
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onChangeBlock(EntityChangeBlockEvent event) {
        String setting = settingOf(event.getEntityType());
        // Lit TNT also counts as changing a block, but that is not its explosion
        if ((setting.equals("enderman") || setting.equals("wither")) && protectedFrom.contains(setting)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onStep(PlayerInteractEvent event) {
        if (event.getAction() == Action.PHYSICAL && event.getClickedBlock() != null
                && event.getClickedBlock().getType() == Material.FARMLAND && protectedFrom.contains("fields")) {
            event.setCancelled(true);
        }
    }

    // Mobs jump on fields too
    @EventHandler(ignoreCancelled = true)
    public void onMobStep(EntityInteractEvent event) {
        if (event.getBlock().getType() == Material.FARMLAND && protectedFrom.contains("fields")) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onHangingBreak(HangingBreakEvent event) {
        if (event.getCause() == HangingBreakEvent.RemoveCause.EXPLOSION && protectedFrom.contains("pictures")) {
            event.setCancelled(true);
        }
    }
}
