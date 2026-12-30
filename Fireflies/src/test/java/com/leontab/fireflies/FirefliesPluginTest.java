package com.leontab.fireflies;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FirefliesPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(FirefliesPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyNightsAndMeadows() {
        assertTrue(FirefliesPlugin.isDark(18_000));
        assertFalse(FirefliesPlugin.isDark(6000));
        assertTrue(FirefliesPlugin.isMeadow(Material.GRASS_BLOCK));
        assertFalse(FirefliesPlugin.isMeadow(Material.STONE));
        assertNull(player.nextMessage());
    }
}
