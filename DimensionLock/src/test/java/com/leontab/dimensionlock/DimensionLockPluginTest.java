package com.leontab.dimensionlock;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.WorldMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DimensionLockPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private WorldMock nether;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        DimensionLockPlugin plugin = MockBukkit.load(DimensionLockPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "dimensionlock.manage", true);
        nether = new WorldMock();
        nether.setEnvironment(World.Environment.NETHER);
        server.addWorld(nether);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean canEnter() {
        PlayerTeleportEvent event = new PlayerTeleportEvent(player, player.getLocation(),
                new Location(nether, 0, 60, 0));
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void closedDimensionsCannotBeEntered() {
        assertTrue(canEnter());
        player.performCommand("dimension close end");
        assertTrue(canEnter());
        player.performCommand("dimension close nether");
        assertFalse(canEnter());
        player.performCommand("dimension open nether");
        assertTrue(canEnter());
    }

    @Test
    void someMayAlwaysGo() {
        player.performCommand("dimension close nether");
        player.nextMessage();
        player.performCommand("dimension close nether");
        assertEquals("§cIt already is closed.", player.nextMessage());
        assertFalse(player.performCommand("dimension close moon"));
        player.addAttachment(MockBukkit.getMock().getPluginManager().getPlugin("DimensionLock"), "dimensionlock.bypass",
                true);
        assertTrue(canEnter());
    }
}
