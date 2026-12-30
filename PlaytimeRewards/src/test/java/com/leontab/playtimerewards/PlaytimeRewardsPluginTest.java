package com.leontab.playtimerewards;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlaytimeRewardsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(PlaytimeRewardsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void presentsComeOnce() {
        server.getScheduler().performTicks(14 * 1200);
        assertNull(player.nextMessage());
        server.getScheduler().performTicks(1200);
        assertEquals("§6You played 15 minutes today. Here is a present!", player.nextMessage());
        server.getScheduler().performTicks(1200);
        assertNull(player.nextMessage());
        assertTrue(player.getInventory().contains(Material.BREAD, 8));
        player.performCommand("rewards");
        assertEquals("§6You played 16 minutes today.", player.nextMessage());
        assertEquals("§aDone: 15 minutes, 8 bread", player.nextMessage());
        assertEquals("§7Next: 30 minutes, 4 iron ingot", player.nextMessage());
    }
}
