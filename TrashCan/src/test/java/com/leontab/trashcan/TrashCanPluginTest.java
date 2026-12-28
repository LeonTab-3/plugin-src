package com.leontab.trashcan;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrashCanPluginTest {

    private PlayerMock player;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        MockBukkit.load(TrashCanPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("trash");
        player.getOpenInventory().getTopInventory().setItem(5, new ItemStack(Material.DIRT, 40));
        player.closeInventory();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theNextTrashCanIsEmpty() {
        player.performCommand("trash");
        assertTrue(player.getOpenInventory().getTopInventory().isEmpty());
        assertFalse(player.getInventory().contains(Material.DIRT));
    }

    @Test
    void mistakesCanBeUndoneOnce() {
        player.performCommand("trash undo");
        player.performCommand("trash undo");
        assertTrue(player.getInventory().contains(Material.DIRT, 40));
        assertFalse(player.getInventory().contains(Material.DIRT, 41));
    }

    @Test
    void anEmptyCanKeepsTheLastItems() {
        player.performCommand("trash");
        player.closeInventory();
        player.performCommand("trash undo");
        assertTrue(player.getInventory().contains(Material.DIRT, 40));
    }
}
