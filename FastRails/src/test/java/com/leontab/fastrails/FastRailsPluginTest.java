package com.leontab.fastrails;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FastRailsPluginTest {

    private ServerMock server;
    private FastRailsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(FastRailsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theBlockBelowDecides() {
        Block rail = player.getWorld().getBlockAt(5, 20, 5);
        assertEquals(0, plugin.speedAt(rail));
        rail.setType(Material.RAIL);
        assertEquals(0.4, plugin.speedAt(rail));
        rail.getRelative(BlockFace.DOWN).setType(Material.GOLD_BLOCK);
        assertEquals(0.8, plugin.speedAt(rail));
        rail.getRelative(BlockFace.DOWN).setType(Material.SOUL_SAND);
        assertEquals(0.15, plugin.speedAt(rail));
    }
}
