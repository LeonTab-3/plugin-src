package org.example.invisarrow;

import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class InvisibleArrowsPlugin extends JavaPlugin implements Listener {

    private static final int LIFE_TICKS = 200;

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    /** A thrown trident has to stay visible, because its owner wants it back. */
    static boolean isHidden(Entity projectile) {
        return projectile instanceof AbstractArrow && !(projectile instanceof Trident);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (isHidden(event.getEntity())) {
            AbstractArrow arrow = (AbstractArrow) event.getEntity();
            // Nobody is told about it, so there is no trail and no fire either
            arrow.setVisibleByDefault(false);
            // Nobody can see it on the ground, so it does not lie around there
            getServer().getScheduler().runTaskLater(this, arrow::remove, LIFE_TICKS);
        }
    }
}
