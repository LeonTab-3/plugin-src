package com.leontab.keeplevels;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class KeepLevelsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(KeepLevelsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean die() {
        PlayerDeathEvent event = new PlayerDeathEvent(player, new ArrayList<>(), 50, 0, 0, 0, "died");
        server.getPluginManager().callEvent(event);
        return event.getKeepLevel();
    }

    @Test
    void itWorksOnce() {
        assertFalse(die());
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 5));
        player.performCommand("insurance");
        player.performCommand("insurance");
        assertTrue(player.getInventory().contains(Material.DIAMOND, 2));
        assertTrue(die());
        assertFalse(die());
    }

    @Test
    void itCostsDiamonds() {
        player.performCommand("insurance");
        assertEquals("§cYou need 3 diamonds.", player.nextMessage());
    }
}
