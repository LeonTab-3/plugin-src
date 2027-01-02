package com.leontab.redstonelimit;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RedstoneLimitPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        RedstoneLimitPlugin plugin = MockBukkit.load(RedstoneLimitPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "redstonelimit.alerts", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private int change(int x, int from, int to) {
        BlockRedstoneEvent event = new BlockRedstoneEvent(player.getWorld().getBlockAt(x, 5, 0), from, to);
        server.getPluginManager().callEvent(event);
        return event.getNewCurrent();
    }

    @Test
    void fastClocksStop() {
        for (int i = 0; i < 60; i++) {
            assertEquals(15, change(1, 0, 15));
            assertEquals(0, change(1, 15, 0));
        }
        assertNull(player.nextMessage());
        assertEquals(0, change(1, 0, 15));
        assertTrue(player.nextMessage().contains("1, 5, 0"));
        assertEquals(15, change(2, 0, 15));
        server.getScheduler().performTicks(200);
        assertEquals(15, change(1, 0, 15));
    }

    @Test
    void slowClocksGoOn() {
        for (int second = 0; second < 30; second++) {
            for (int i = 0; i < 5; i++) {
                assertEquals(15, change(1, 0, 15));
                change(1, 15, 0);
            }
            assertEquals(7, change(1, 7, 7));
            server.getScheduler().performTicks(20);
        }
        assertNull(player.nextMessage());
    }
}
