package com.leontab.loans;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoansPluginTest {

    private ServerMock server;
    private LoansPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LoansPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("loan 10");
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void aLoanCostsInterest() {
        assertEquals(10, Diamonds.count(player));
        player.performCommand("loan 5");
        assertEquals("§cFirst pay your old loan back.", player.nextMessage());
        player.performCommand("loan pay 4");
        assertEquals("§aYou paid 4 diamonds back. 8 are left.", player.nextMessage());
        player.performCommand("loan pay");
        assertEquals("§cYou need 8 diamonds.", player.nextMessage());
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 5));
        player.performCommand("loan pay");
        assertEquals("§aYou paid 8 diamonds back. Your loan is gone.", player.nextMessage());
        assertEquals(3, Diamonds.count(player));
    }

    @Test
    void lateLoansAreCollected() {
        plugin.collect(System.currentTimeMillis());
        assertEquals(10, Diamonds.count(player));
        plugin.collect(System.currentTimeMillis() + 4 * 86_400_000L);
        assertEquals(0, Diamonds.count(player));
        player.nextMessage();
        assertEquals("§aYou paid 10 diamonds back. 2 are left.", player.nextMessage());
    }
}
