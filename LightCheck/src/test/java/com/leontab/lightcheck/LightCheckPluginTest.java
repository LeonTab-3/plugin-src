package com.leontab.lightcheck;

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

class LightCheckPluginTest {

    private LightCheckPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        plugin = MockBukkit.load(LightCheckPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "lightcheck.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theCommandTurnsItOnAndOff() {
        player.performCommand("lightcheck");
        assertTrue(plugin.isWatching(player));
        player.performCommand("lightcheck");
        assertFalse(plugin.isWatching(player));
    }

    @Test
    void nothingSpawnsInTheAirOrInAWall() {
        Block block = player.getWorld().getBlockAt(0, 50, 0);
        block.setType(Material.AIR);
        block.getRelative(BlockFace.DOWN).setType(Material.AIR);
        assertFalse(LightCheckPlugin.canSpawnAt(block));
        block.getRelative(BlockFace.DOWN).setType(Material.STONE);
        block.getRelative(BlockFace.UP).setType(Material.STONE);
        assertFalse(LightCheckPlugin.canSpawnAt(block));
    }
}
