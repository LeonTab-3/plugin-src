package com.leontab.explosionheal;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExplosionHealPluginTest {

    private ServerMock server;
    private ExplosionHealPlugin plugin;
    private PlayerMock player;
    private Block stone;
    private Block grass;
    private List<Block> blocks;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ExplosionHealPlugin.class);
        player = server.addPlayer("Player");
        stone = player.getWorld().getBlockAt(5, 20, 5);
        grass = player.getWorld().getBlockAt(5, 21, 5);
        stone.setType(Material.STONE);
        grass.setType(Material.DIRT);
        blocks = new ArrayList<>(List.of(grass, stone));
        plugin.remember(blocks);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theHoleDisappears() {
        assertTrue(blocks.isEmpty());
        assertEquals(Material.AIR, stone.getType());
        server.getScheduler().performTicks(401);
        assertEquals(Material.STONE, stone.getType());
        assertEquals(Material.AIR, grass.getType());
        server.getScheduler().performTicks(2);
        assertEquals(Material.DIRT, grass.getType());
    }

    @Test
    void newBuildingsStay() {
        stone.setType(Material.GOLD_BLOCK);
        server.getScheduler().performTicks(500);
        assertEquals(Material.GOLD_BLOCK, stone.getType());
    }
}
