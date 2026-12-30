package com.leontab.fishtrap;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FishTrapPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(FishTrapPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void everyFishNeedsBait() {
        Inventory barrel = server.createInventory(null, 27);
        assertFalse(FishTrapPlugin.fish(barrel, 0));
        barrel.addItem(new ItemStack(Material.BREAD, 2));
        assertTrue(FishTrapPlugin.fish(barrel, 0));
        assertTrue(FishTrapPlugin.fish(barrel, 60));
        assertFalse(FishTrapPlugin.fish(barrel, 0));
        assertTrue(barrel.contains(Material.COD));
        assertTrue(barrel.contains(Material.SALMON));
        assertFalse(barrel.contains(Material.BREAD));
    }

    @Test
    void itNeedsWater() {
        Block block = player.getWorld().getBlockAt(5, 8, 5);
        assertFalse(FishTrapPlugin.hasWater(block));
        for (BlockFace side : List.of(BlockFace.UP, BlockFace.EAST, BlockFace.WEST)) {
            block.getRelative(side).setType(Material.WATER);
        }
        assertTrue(FishTrapPlugin.hasWater(block));
        assertFalse(FishTrapPlugin.isTrap(block));
    }
}
