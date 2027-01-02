package com.leontab.campfirerest;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CampfireRestPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(CampfireRestPlugin.class);
        player = server.addPlayer("Player");
        player.setHealth(10);
        player.getWorld().getBlockAt(player.getLocation().add(3, 0, 0)).setType(Material.CAMPFIRE);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void restingHeals() {
        server.getScheduler().performTicks(80);
        assertEquals(10, player.getHealth());
        server.getScheduler().performTicks(160);
        assertEquals(12, player.getHealth());
        player.teleport(player.getLocation().add(3, 0, 0));
        server.getScheduler().performTicks(80);
        assertEquals(12, player.getHealth());
        player.teleport(player.getLocation().add(30, 0, 0));
        server.getScheduler().performTicks(400);
        assertEquals(12, player.getHealth());
    }

    @Test
    void onlyFiresNearbyCount() {
        Block middle = player.getWorld().getBlockAt(100, 20, 100);
        assertFalse(CampfireRestPlugin.isFireNear(middle, 4));
        middle.getRelative(-4, 1, 4).setType(Material.SOUL_CAMPFIRE);
        assertTrue(CampfireRestPlugin.isFireNear(middle, 4));
        assertFalse(CampfireRestPlugin.isFireNear(middle, 3));
    }
}
