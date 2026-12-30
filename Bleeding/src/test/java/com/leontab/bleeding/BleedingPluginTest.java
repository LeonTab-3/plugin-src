package com.leontab.bleeding;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BleedingPluginTest {

    private ServerMock server;
    private BleedingPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BleedingPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void aWoundHurtsForAWhile() {
        plugin.wound(player);
        assertTrue(player.nextMessage().startsWith("§4You are bleeding!"));
        server.getScheduler().performTicks(60);
        assertEquals(17, player.getHealth());
        server.getScheduler().performTicks(100);
        assertEquals(15, player.getHealth());
        assertEquals("§aThe bleeding stopped.", player.nextMessage());
    }

    @Test
    void restHelps() {
        plugin.wound(player);
        player.nextMessage();
        player.setSneaking(true);
        server.getScheduler().performTicks(20);
        assertEquals("§aThe bleeding stopped.", player.nextMessage());
        assertEquals(20, player.getHealth());
    }

    @Test
    void nobodyDies() {
        player.setHealth(1);
        plugin.wound(player);
        server.getScheduler().performTicks(200);
        assertEquals(1, player.getHealth());
    }
}
