package com.leontab.supplydrop;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.event.block.BlockBreakEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SupplyDropPluginTest {

    private static final int MINUTE = 60 * 20;

    private ServerMock server;
    private SupplyDropPlugin plugin;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        server.addSimpleWorld("world");
        plugin = MockBukkit.load(SupplyDropPlugin.class);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void dropPlacesAFilledChest() {
        assertTrue(plugin.startDrop());
        Block block = plugin.getChest();
        assertEquals(Material.CHEST, block.getType());
        assertFalse(((Chest) block.getState()).getBlockInventory().isEmpty());
    }

    @Test
    void unopenedChestDisappears() {
        plugin.startDrop();
        Block block = plugin.getChest();
        server.getScheduler().performTicks(15 * MINUTE);
        assertEquals(Material.AIR, block.getType());
        assertNull(plugin.getChest());
    }

    @Test
    void foundChestStays() {
        plugin.startDrop();
        Block block = plugin.getChest();
        server.getPluginManager().callEvent(new BlockBreakEvent(block, server.addPlayer()));
        assertNull(plugin.getChest());
        server.getScheduler().performTicks(15 * MINUTE);
        assertEquals(Material.CHEST, block.getType());
    }

    @Test
    void dropsByItselfOnlyWithEnoughPlayers() {
        server.addPlayer();
        server.getScheduler().performTicks(30 * MINUTE);
        assertNull(plugin.getChest());
        server.addPlayer();
        server.getScheduler().performTicks(30 * MINUTE);
        assertNotNull(plugin.getChest());
    }

    @Test
    void wrongLootIsRejected() {
        assertEquals(new Loot(Material.DIAMOND, 2, 6, 80), Loot.parse("DIAMOND 2 6 80"));
        assertThrows(IllegalArgumentException.class, () -> Loot.parse("DIAMOND 2 6"));
        assertThrows(IllegalArgumentException.class, () -> Loot.parse("DIAMONT 2 6 80"));
        assertThrows(IllegalArgumentException.class, () -> Loot.parse("DIAMOND 6 2 80"));
        assertThrows(IllegalArgumentException.class, () -> Loot.parse("TOTEM_OF_UNDYING 1 5 80"));
    }
}
