package com.leontab.slimeboots;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SlimeBootsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        SlimeBootsPlugin plugin = MockBukkit.load(SlimeBootsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "slimeboots.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean fall() {
        EntityDamageEvent event = new EntityDamageEvent(player, EntityDamageEvent.DamageCause.FALL, 10);
        player.setFallDistance(13);
        server.getPluginManager().callEvent(event);
        server.getScheduler().performOneTick();
        return !event.isCancelled();
    }

    @Test
    void fallingBecomesBouncing() {
        assertTrue(fall());
        player.performCommand("slimeboots");
        player.getInventory().setBoots(player.getInventory().getItem(0));
        assertFalse(fall());
        assertEquals(SlimeBootsPlugin.speedFor(13), player.getVelocity().getY(), 0.001);
        player.setVelocity(new Vector());
        player.setSneaking(true);
        assertFalse(fall());
        assertEquals(0, player.getVelocity().getY());
    }

    @Test
    void highFallsAreLimited() {
        assertTrue(SlimeBootsPlugin.speedFor(5) < SlimeBootsPlugin.speedFor(20));
        assertEquals(2.2, SlimeBootsPlugin.speedFor(300));
    }
}
