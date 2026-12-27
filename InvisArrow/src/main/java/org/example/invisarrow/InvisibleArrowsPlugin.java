package org.example.invisarrow;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Arrow;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class InvisibleArrowsPlugin extends JavaPlugin implements Listener {

    private ProtocolManager protocolManager;

    @Override
    public void onEnable() {
        getLogger().info("InvisibleArrowsPlugin has been enabled!");
        Bukkit.getPluginManager().registerEvents(this, this);

        protocolManager = ProtocolLibrary.getProtocolManager();
        protocolManager.addPacketListener(new PacketAdapter(this, PacketType.Play.Server.SPAWN_ENTITY) {
            @Override
            public void onPacketSending(PacketEvent event) {
                if (event.getPacket().getEntityModifier(event).read(0) instanceof Arrow) {
                    event.setCancelled(true);
                }
            }
        });
    }

    @Override
    public void onDisable() {
        if (protocolManager != null) {
            protocolManager.removePacketListeners(this);
        }
        getLogger().info("InvisibleArrowsPlugin has been disabled!");
    }

    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (event.getEntity() instanceof Arrow) {
            Arrow arrow = (Arrow) event.getEntity();

            // Hide the critical (trail) effect
            arrow.setCritical(false);

            // Hide fire effect if any
            arrow.setVisualFire(false);

            // Remove the arrow after 10 seconds (200 ticks), because nobody can see it on the ground
            Bukkit.getScheduler().runTaskLater(this, arrow::remove, 200L);
        }
    }
}
