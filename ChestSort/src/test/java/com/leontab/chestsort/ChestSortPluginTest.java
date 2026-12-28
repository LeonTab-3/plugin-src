package com.leontab.chestsort;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChestSortPluginTest {

    private PlayerMock player;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        MockBukkit.load(ChestSortPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void stacksAreMergedAndOrdered() {
        Inventory chest = Bukkit.createInventory(null, 27);
        chest.setItem(3, new ItemStack(Material.STONE, 40));
        chest.setItem(9, new ItemStack(Material.DIRT, 5));
        chest.setItem(20, new ItemStack(Material.STONE, 40));
        chest.setItem(26, new ItemStack(Material.IRON_SWORD));
        chest.setItem(25, new ItemStack(Material.IRON_SWORD));

        ChestSortPlugin.sort(chest, 0, 27);
        assertEquals(new ItemStack(Material.DIRT, 5), chest.getItem(0));
        assertEquals(new ItemStack(Material.IRON_SWORD), chest.getItem(1));
        assertEquals(new ItemStack(Material.IRON_SWORD), chest.getItem(2));
        assertEquals(new ItemStack(Material.STONE, 64), chest.getItem(3));
        assertEquals(new ItemStack(Material.STONE, 16), chest.getItem(4));
        assertNull(chest.getItem(5));
        assertNull(chest.getItem(26));
    }

    @Test
    void oversizedStacksKeepTheirItems() {
        Inventory chest = Bukkit.createInventory(null, 27);
        chest.setItem(5, new ItemStack(Material.STONE, 100));
        chest.setItem(6, new ItemStack(Material.STONE, 10));
        ChestSortPlugin.sort(chest, 0, 27);
        assertEquals(110, chest.getItem(0).getAmount() + chest.getItem(1).getAmount());
    }

    @Test
    void commandLeavesTheHotbarAlone() {
        player.getInventory().setItem(4, new ItemStack(Material.TORCH));
        player.getInventory().setItem(30, new ItemStack(Material.DIRT, 7));
        player.performCommand("sort");
        assertEquals(new ItemStack(Material.TORCH), player.getInventory().getItem(4));
        assertEquals(new ItemStack(Material.DIRT, 7), player.getInventory().getItem(9));
        assertNull(player.getInventory().getItem(30));
    }
}
