package com.leontab.chunkhopper;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChunkHopperPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ChunkHopperPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void whatDoesNotFitStays() {
        Inventory inventory = Bukkit.createInventory(null, 9);
        for (int slot = 0; slot < 8; slot++) {
            inventory.setItem(slot, new ItemStack(Material.STONE, 64));
        }
        Item dirt = player.getWorld().dropItem(player.getLocation(), new ItemStack(Material.DIRT, 40));
        ChunkHopperPlugin.collect(dirt, inventory);
        assertTrue(dirt.isDead());
        Item more = player.getWorld().dropItem(player.getLocation(), new ItemStack(Material.DIRT, 40));
        ChunkHopperPlugin.collect(more, inventory);
        assertEquals(64, inventory.getItem(8).getAmount());
        assertEquals(16, more.getItemStack().getAmount());
        assertFalse(more.isDead());
    }

    @Test
    void equalItemsFillTheStacks() {
        Inventory inventory = Bukkit.createInventory(null, 9);
        inventory.setItem(0, new ItemStack(Material.DIRT, 60));
        Item dirt = player.getWorld().dropItem(player.getLocation(), new ItemStack(Material.DIRT, 10));
        ChunkHopperPlugin.collect(dirt, inventory);
        assertTrue(dirt.isDead());
        assertEquals(64, inventory.getItem(0).getAmount());
        assertEquals(6, inventory.getItem(1).getAmount());
    }
}
