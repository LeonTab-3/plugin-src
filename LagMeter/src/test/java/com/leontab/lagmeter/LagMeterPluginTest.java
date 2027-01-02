package com.leontab.lagmeter;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LagMeterPluginTest {

    private ServerMock server;
    private LagMeterPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LagMeterPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "lagmeter.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void slowSecondsLowerTheAverage() {
        for (int i = 0; i < 60; i++) {
            plugin.measure(1);
        }
        assertEquals(20, plugin.average(60), 0.001);
        for (int i = 0; i < 5; i++) {
            plugin.measure(2);
        }
        assertEquals(10, plugin.average(5), 0.001);
        assertEquals((55 * 20 + 5 * 10) / 60.0, plugin.average(60), 0.001);
        player.performCommand("lag");
        assertTrue(player.nextMessage().contains("10.0 now"));
    }

    @Test
    void everybodyHasAnOwnBar() {
        player.performCommand("lag bar");
        assertEquals("§aThe bar shows the speed of the server.", player.nextMessage());
        plugin.measure(1);
        player.performCommand("lag bar");
        assertEquals("§eThe bar is gone.", player.nextMessage());
        assertFalse(player.performCommand("lag everything"));
    }
}
