package com.leontab.luckywheel;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LuckyWheelPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(LuckyWheelPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onceADay() {
        player.performCommand("wheel");
        server.getScheduler().performTicks(200);
        assertTrue(player.nextMessage().startsWith("§aYou win "));
        assertFalse(player.getInventory().isEmpty());
        player.performCommand("wheel");
        assertEquals("§cYou already turned it today. Come back tomorrow.", player.nextMessage());
    }

    @Test
    void closingPaysAtOnce() {
        player.performCommand("wheel");
        player.closeInventory();
        assertTrue(player.nextMessage().startsWith("§aYou win "));
        server.getScheduler().performTicks(200);
        assertNull(player.nextMessage());
    }
}
