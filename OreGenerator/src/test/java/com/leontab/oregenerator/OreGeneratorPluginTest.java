package com.leontab.oregenerator;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.event.block.BlockFormEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OreGeneratorPluginTest {

    private ServerMock server;
    private OreGeneratorPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(OreGeneratorPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void generatorsMakeOres() {
        Map<Material, Integer> found = new HashMap<>();
        for (int i = 0; i < 20_000; i++) {
            found.merge(plugin.choose(), 1, Integer::sum);
        }
        assertTrue(found.get(Material.COBBLESTONE) > 13_000);
        assertTrue(found.get(Material.COAL_ORE) > found.get(Material.GOLD_ORE));
        assertTrue(found.containsKey(Material.DIAMOND_ORE));
    }

    @Test
    void onlyCobblestoneChanges() {
        Block block = player.getWorld().getBlockAt(5, 20, 5);
        BlockState obsidian = block.getState();
        obsidian.setType(Material.OBSIDIAN);
        server.getPluginManager().callEvent(new BlockFormEvent(block, obsidian));
        assertEquals(Material.OBSIDIAN, obsidian.getType());
    }
}
