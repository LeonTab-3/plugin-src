package com.leontab.buyorders;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BuyOrdersPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock seller;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(BuyOrdersPlugin.class);
        player = server.addPlayer("Player");
        seller = server.addPlayer("Seller");
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 10));
        player.performCommand("order create oak_log 100 4");
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void anOrderIsDelivered() {
        assertTrue(player.getInventory().contains(Material.DIAMOND, 6));
        seller.performCommand("order deliver 1");
        assertEquals("§cYou need 100 oak_log.", seller.nextMessage());
        seller.getInventory().addItem(new ItemStack(Material.OAK_LOG, 64), new ItemStack(Material.OAK_LOG, 50));
        seller.performCommand("order deliver 1");
        assertEquals("§aDelivered! You got 4 diamonds.", seller.nextMessage());
        assertTrue(seller.getInventory().containsAtLeast(new ItemStack(Material.OAK_LOG), 14));
        assertFalse(seller.getInventory().containsAtLeast(new ItemStack(Material.OAK_LOG), 15));
        player.performCommand("order collect");
        assertTrue(player.getInventory().containsAtLeast(new ItemStack(Material.OAK_LOG), 100));
    }

    @Test
    void onlyTheOwnerCancels() {
        seller.performCommand("order cancel 1");
        assertEquals("§cThis is not your order.", seller.nextMessage());
        player.performCommand("order cancel 1");
        assertTrue(player.getInventory().containsAtLeast(new ItemStack(Material.DIAMOND), 10));
        player.nextMessage();
        player.performCommand("order cancel 1");
        assertEquals("§cThere is no order with this number.", player.nextMessage());
    }
}
