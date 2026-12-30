package com.leontab.growingborder;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GrowingBorderPluginTest {

    private ServerMock server;
    private GrowingBorderPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(GrowingBorderPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theSizeGrows() {
        assertEquals(1000, plugin.sizeAfter(0));
        assertEquals(1300, plugin.sizeAfter(3));
        assertEquals(10_000, plugin.sizeAfter(500));
        player.performCommand("growborder");
        assertTrue(player.nextMessage().contains("turned off"));
        plugin.getConfig().set("enabled", true);
        plugin.onEnable();
        player.performCommand("growborder");
        assertEquals("§bThe world is 1000 blocks wide. Tomorrow it is 1100.", player.nextMessage());
    }
}
