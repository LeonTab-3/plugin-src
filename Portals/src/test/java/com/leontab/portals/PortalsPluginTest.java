package com.leontab.portals;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PortalsPluginTest {

    private ServerMock server;
    private PortalsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(PortalsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "portals.manage", true);
        create("a", 10);
        create("b", 100);
        create("c", 200);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Location at(double x) {
        return new Location(player.getWorld(), x + 0.5, 60, 0.5);
    }

    private void create(String name, int x) {
        player.setLocation(at(x));
        player.performCommand("portal create " + name);
    }

    /** Walks into the block at this x and returns where the player comes out. */
    private int walkTo(int x) {
        player.setLocation(at(x - 1));
        player.simulatePlayerMove(at(x));
        server.getScheduler().performOneTick();
        return player.getLocation().getBlockX();
    }

    @Test
    void connectedPortalsWorkInBothDirections() {
        assertEquals(10, walkTo(10));
        player.performCommand("portal link a b");
        assertEquals(100, walkTo(10));
        assertEquals(10, walkTo(100));
        assertEquals(50, walkTo(50));
    }

    @Test
    void newConnectionsReplaceOldOnes() {
        player.performCommand("portal link a b");
        player.performCommand("portal link b c");
        assertEquals(10, walkTo(10));
        assertEquals(200, walkTo(100));
    }

    @Test
    void deletedPortalsStopWorking() {
        player.performCommand("portal link a b");
        player.performCommand("portal delete b");
        assertEquals(10, walkTo(10));
        assertEquals(100, walkTo(100));
    }

    @Test
    void portalsSurviveARestart() {
        player.performCommand("portal link a b");
        plugin.onEnable();
        assertEquals(100, walkTo(10));
    }
}
