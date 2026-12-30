package com.leontab.biomehunt;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BiomeHuntPluginTest {

    private ServerMock server;
    private BiomeHuntPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BiomeHuntPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void everyBiomeCountsOnce() {
        for (int i = 0; i < 9; i++) {
            plugin.visit(player, "biome_" + i);
            plugin.visit(player, "biome_" + i);
            assertEquals("§bNew biome: biome " + i + " (" + (i + 1) + ")", player.nextMessage());
        }
        assertNull(player.nextMessage());
        assertEquals(0, Diamonds.count(player));
        plugin.visit(player, "desert");
        player.nextMessage();
        assertEquals("§6Player has found 10 biomes!", player.nextMessage());
        assertEquals(3, Diamonds.count(player));
        PlayerMock friend = server.addPlayer("Friend");
        plugin.visit(friend, "desert");
        player.performCommand("biomehunt");
        assertTrue(player.nextMessage().endsWith("biome 8, desert"));
        assertEquals("§e1. Player: 10", player.nextMessage());
        assertEquals("§e2. Friend: 1", player.nextMessage());
    }
}
