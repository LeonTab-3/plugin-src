package com.leontab.stockmarket;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class StockMarketPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(StockMarketPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void sharesAreTraded() {
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 40));
        player.performCommand("stocks buy creepercorp 3");
        assertEquals("§aBought 3 shares of CreeperCorp for 33 diamonds.", player.nextMessage());
        player.performCommand("stocks sell CreeperCorp 4");
        assertEquals("§cYou only have 3 shares.", player.nextMessage());
        player.performCommand("stocks sell CreeperCorp 3");
        assertEquals("§aSold 3 shares of CreeperCorp for 27 diamonds.", player.nextMessage());
        assertTrue(player.getInventory().containsAtLeast(new ItemStack(Material.DIAMOND), 34));
    }

    @Test
    void pricesStayInTheirRange() {
        Random random = new Random(1);
        double price = 10;
        for (int i = 0; i < 10_000; i++) {
            price = StockMarketPlugin.next(price, 10, random.nextGaussian());
            assertTrue(price >= 2 && price <= 50);
        }
        assertTrue(StockMarketPlugin.next(50, 10, 0) < 50);
        assertTrue(StockMarketPlugin.next(2, 10, 0) > 2);
    }
}
