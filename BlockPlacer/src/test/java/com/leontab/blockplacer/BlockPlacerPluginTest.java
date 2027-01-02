package com.leontab.blockplacer;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlockPlacerPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(BlockPlacerPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void seedsNeedFarmland() {
        Block block = player.getWorld().getBlockAt(5, 20, 5);
        ItemStack seeds = new ItemStack(Material.WHEAT_SEEDS);
        assertNull(BlockPlacerPlugin.blockFor(seeds, block));
        block.getRelative(BlockFace.DOWN).setType(Material.FARMLAND);
        assertEquals(Material.WHEAT, BlockPlacerPlugin.blockFor(seeds, block));
        assertEquals(Material.STONE, BlockPlacerPlugin.blockFor(new ItemStack(Material.STONE), block));
        assertNull(BlockPlacerPlugin.blockFor(new ItemStack(Material.DIAMOND), block));
        assertNull(BlockPlacerPlugin.blockFor(new ItemStack(Material.OAK_DOOR), block));
    }

    @Test
    void boxesWithItemsStayInside() {
        Block block = player.getWorld().getBlockAt(5, 20, 5);
        assertNull(BlockPlacerPlugin.blockFor(new ItemStack(Material.SHULKER_BOX), block));
        block.getRelative(BlockFace.DOWN).setType(Material.FARMLAND);
        assertEquals(Material.CARROTS, BlockPlacerPlugin.blockFor(new ItemStack(Material.CARROT), block));
        assertEquals(Material.BEETROOTS, BlockPlacerPlugin.blockFor(new ItemStack(Material.BEETROOT_SEEDS), block));
    }
}
