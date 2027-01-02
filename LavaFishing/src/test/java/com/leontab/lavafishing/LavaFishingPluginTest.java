package com.leontab.lavafishing;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LavaFishingPluginTest {

    private ServerMock server;
    private LavaFishingPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LavaFishingPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void thereIsAReward() {
        plugin.reward(player);
        assertTrue(player.nextMessage().startsWith("§6You caught "));
        assertFalse(player.getInventory().isEmpty());
    }

    @Test
    void commonThingsComeSoon() {
        for (int i = 0; i < 200; i++) {
            plugin.reward(player);
        }
        assertTrue(player.getInventory().contains(Material.MAGMA_CREAM));
    }
}
