package com.leontab.roulette;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoulettePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Table game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(RoulettePlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("roulette");
        game = (Table) player.getOpenInventory().getTopInventory().getHolder();
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 10));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private int diamonds() {
        return Diamonds.count(player);
    }

    @Test
    void theFieldsPayDifferently() {
        assertEquals(36, Table.pays(7, 7));
        assertEquals(0, Table.pays(7, 8));
        assertEquals(2, Table.pays(Table.RED, 7));
        assertEquals(0, Table.pays(Table.RED, 8));
        assertEquals(2, Table.pays(Table.EVEN, 8));
        assertEquals(0, Table.pays(Table.EVEN, 0));
        assertEquals(0, Table.pays(Table.BLACK, 0));
    }

    @Test
    void betsArePaid() {
        game.click(player, 7, false);
        game.click(player, Table.RED, false);
        assertEquals(8, diamonds());
        game.roll(player, 7);
        assertEquals(8 + 38, diamonds());
        assertEquals("§aIt is 7 red. You get 38 diamonds.", player.nextMessage());
    }

    @Test
    void openBetsGoBack() {
        game.click(player, 0, false);
        game.click(player, 0, false);
        assertEquals(8, diamonds());
        player.closeInventory();
        assertEquals(10, diamonds());
    }
}
