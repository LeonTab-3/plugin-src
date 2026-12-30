package com.leontab.caveins;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockBreakEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CaveInsPluginTest {

    private ServerMock server;
    private CaveInsPlugin plugin;
    private PlayerMock player;
    private Block block;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(CaveInsPlugin.class);
        player = server.addPlayer("Player");
        plugin.getConfig().set("chance", 100);
        block = player.getWorld().getBlockAt(10, 20, 10);
        block.setType(Material.STONE);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String mine() {
        server.getPluginManager().callEvent(new BlockBreakEvent(block, player));
        return player.nextMessage();
    }

    @Test
    void woodHoldsTheCeiling() {
        assertEquals("§cCrack! The ceiling is coming down.", mine());
        block.getRelative(3, 0, 0).setType(Material.OAK_FENCE);
        assertNull(mine());
        block.getRelative(3, 0, 0).setType(Material.AIR);
        plugin.getConfig().set("below", 20);
        assertNull(mine());
    }

    @Test
    void onlyTheLowestLayerFalls() {
        block.setType(Material.AIR);
        block.getRelative(0, 2, 0).setType(Material.STONE);
        block.getRelative(0, 3, 0).setType(Material.STONE);
        block.getRelative(1, 1, 0).setType(Material.DIAMOND_ORE);
        assertEquals(List.of(block.getRelative(0, 2, 0)), CaveInsPlugin.ceiling(block));
    }
}
