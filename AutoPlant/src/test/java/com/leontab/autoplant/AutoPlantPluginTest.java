package com.leontab.autoplant;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AutoPlantPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Block block;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(AutoPlantPlugin.class);
        player = server.addPlayer("Player");
        block = player.getWorld().getBlockAt(5, 20, 5);
        block.getRelative(BlockFace.DOWN).setType(Material.GRASS_BLOCK);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Item drop(Material material, int amount) {
        return player.getWorld().dropItem(block.getLocation().add(0.5, 0, 0.5), new ItemStack(material, amount));
    }

    @Test
    void oneSaplingIsPlanted() {
        Item item = drop(Material.OAK_SAPLING, 3);
        assertTrue(AutoPlantPlugin.plant(item));
        assertEquals(Material.OAK_SAPLING, block.getType());
        assertEquals(2, item.getItemStack().getAmount());
        assertFalse(AutoPlantPlugin.plant(item));
    }

    @Test
    void seedsNeedFarmland() {
        Item item = drop(Material.CARROT, 1);
        assertFalse(AutoPlantPlugin.plant(item));
        block.getRelative(BlockFace.DOWN).setType(Material.FARMLAND);
        assertTrue(AutoPlantPlugin.plant(item));
        assertEquals(Material.CARROTS, block.getType());
        assertTrue(item.isDead());
    }
}
