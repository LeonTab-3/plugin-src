package com.leontab.pearlrider;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.EnderPearl;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PearlRiderPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(PearlRiderPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private EnderPearl fly() {
        EnderPearl pearl = player.getWorld().spawn(player.getLocation(), EnderPearl.class);
        pearl.setShooter(player);
        server.getPluginManager().callEvent(new ProjectileLaunchEvent(pearl));
        server.getScheduler().performOneTick();
        return pearl;
    }

    @Test
    void playersSitOnThePearl() {
        EnderPearl pearl = fly();
        assertEquals(List.of(player), pearl.getPassengers());
        assertNull(pearl.getShooter());
    }

    @Test
    void itCanBeTurnedOff() {
        player.performCommand("pearlrider");
        assertEquals("§ePearl riding is off.", player.nextMessage());
        assertTrue(fly().getPassengers().isEmpty());
    }
}
