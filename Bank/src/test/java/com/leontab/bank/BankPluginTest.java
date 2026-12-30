package com.leontab.bank;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BankPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(BankPlugin.class);
        player = server.addPlayer("Player");
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 50));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void diamondsGoInAndOut() {
        player.performCommand("bank deposit 30");
        assertEquals("§aDone. You have 30 diamonds in the bank.", player.nextMessage());
        assertTrue(player.getInventory().contains(Material.DIAMOND, 20));
        player.performCommand("bank deposit 21");
        assertEquals("§cYou only have 20 diamonds with you.", player.nextMessage());
        player.performCommand("bank withdraw all");
        assertTrue(player.getInventory().contains(Material.DIAMOND, 50));
        assertEquals("§aDone. You have 0 diamonds in the bank.", player.nextMessage());
        player.performCommand("bank withdraw 1");
        assertEquals("§cYou only have 0 diamonds in the bank.", player.nextMessage());
    }

    @Test
    void interestGrows() {
        assertEquals(102, BankPlugin.grow(100, 1, 2, 1000));
        assertEquals(104, BankPlugin.grow(100, 2, 2, 1000));
        assertEquals(6, BankPlugin.grow(5, 1, 2, 1000));
        assertEquals(5020, BankPlugin.grow(5000, 1, 2, 1000));
        assertEquals(0, BankPlugin.grow(0, 100, 2, 1000));
        assertEquals(5, BankPlugin.grow(5, 10, 0, 1000));
    }
}
