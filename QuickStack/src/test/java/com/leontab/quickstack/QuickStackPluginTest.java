package com.leontab.quickstack;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuickStackPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Inventory chest;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(QuickStackPlugin.class);
        player = server.addPlayer("Player");
        chest = server.createInventory(null, 9);
        chest.setItem(0, new ItemStack(Material.DIRT, 60));
        player.getInventory().setItem(0, new ItemStack(Material.DIRT, 5));
        player.getInventory().setItem(20, new ItemStack(Material.DIRT, 10));
        player.getInventory().setItem(21, new ItemStack(Material.STONE, 10));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyTheSameKindMoves() {
        assertEquals(10, QuickStackPlugin.stack(player.getInventory(), chest));
        assertEquals(5, player.getInventory().getItem(0).getAmount());
        assertNull(player.getInventory().getItem(20));
        assertEquals(Material.STONE, player.getInventory().getItem(21).getType());
        assertTrue(chest.containsAtLeast(new ItemStack(Material.DIRT), 70));
    }

    @Test
    void fullChestsTakeWhatFits() {
        for (int slot = 1; slot < 9; slot++) {
            chest.setItem(slot, new ItemStack(Material.BRICKS, 64));
        }
        assertEquals(4, QuickStackPlugin.stack(player.getInventory(), chest));
        assertEquals(6, player.getInventory().getItem(20).getAmount());
    }

    @Test
    void withoutChestsNothingHappens() {
        player.setLocation(new Location(player.getWorld(), 0, 70, 0));
        player.performCommand("quickstack");
        assertEquals("§eNothing fits into the chests around you.", player.nextMessage());
        assertEquals(10, player.getInventory().getItem(20).getAmount());
    }
}
