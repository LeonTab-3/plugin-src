package com.leontab.afk;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AfkPluginTest {

    private ServerMock server;
    private AfkPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(AfkPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void turnHead() {
        Location location = player.getLocation().clone();
        location.setYaw(location.getYaw() + 10);
        player.simulatePlayerMove(location);
    }

    @Test
    void idlePlayersAreAwayUntilTheyDoSomething() {
        server.getScheduler().performTicks(299 * 20);
        assertFalse(plugin.isAway(player));
        server.getScheduler().performTicks(2 * 20);
        assertTrue(plugin.isAway(player));
        turnHead();
        assertFalse(plugin.isAway(player));
    }

    @Test
    void activityStartsTheTimeAgain() {
        server.getScheduler().performTicks(200 * 20);
        turnHead();
        server.getScheduler().performTicks(200 * 20);
        assertFalse(plugin.isAway(player));
    }

    @Test
    void beingPushedIsNoActivity() {
        player.performCommand("afk");
        player.simulatePlayerMove(player.getLocation().clone().add(1, 0, 0));
        assertTrue(plugin.isAway(player));
    }

    @Test
    void commandWorksInBothDirections() {
        player.performCommand("afk");
        assertTrue(plugin.isAway(player));
        player.performCommand("afk");
        assertFalse(plugin.isAway(player));
    }
}
