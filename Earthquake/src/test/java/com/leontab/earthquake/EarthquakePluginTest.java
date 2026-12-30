package com.leontab.earthquake;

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

class EarthquakePluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        EarthquakePlugin plugin = MockBukkit.load(EarthquakePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "earthquake.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyLooseBlocksFall() {
        Block block = player.getWorld().getBlockAt(5, 20, 5);
        block.setType(Material.GRAVEL);
        assertTrue(EarthquakePlugin.canFall(block));
        block.setType(Material.STONE);
        assertFalse(EarthquakePlugin.canFall(block));
        block.setType(Material.SAND);
        block.getRelative(BlockFace.DOWN).setType(Material.STONE);
        assertFalse(EarthquakePlugin.canFall(block));
    }
}
