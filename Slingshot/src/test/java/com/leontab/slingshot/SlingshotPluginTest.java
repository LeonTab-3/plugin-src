package com.leontab.slingshot;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SlingshotPluginTest {

    private ServerMock server;
    private SlingshotPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SlingshotPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean isHurt() {
        EntityDamageEvent event = new EntityDamageEvent(player, EntityDamageEvent.DamageCause.FALL, 10);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void theFlightIsSafeOnce() {
        Location place = player.getLocation();
        place.setYaw(-90);
        place.setPitch(0);
        player.setLocation(place);
        plugin.shoot(player, 1);
        assertEquals(3.5, player.getVelocity().getX(), 0.01);
        assertEquals(0.6, player.getVelocity().getY(), 0.01);
        assertFalse(isHurt());
        assertTrue(isHurt());
    }

    @Test
    void onlyTheRightBlocksWork() {
        player.setLocation(new Location(player.getWorld(), 0.5, 7, 0.5));
        player.getWorld().getBlockAt(0, 6, 0).setType(Material.SLIME_BLOCK);
        server.getPluginManager().callEvent(new PlayerToggleSneakEvent(player, true));
        server.getPluginManager().callEvent(new PlayerToggleSneakEvent(player, false));
        assertTrue(isHurt());
        player.getWorld().getBlockAt(0, 5, 0).setType(Material.PISTON);
        server.getPluginManager().callEvent(new PlayerToggleSneakEvent(player, true));
        server.getPluginManager().callEvent(new PlayerToggleSneakEvent(player, false));
        assertFalse(isHurt());
    }
}
