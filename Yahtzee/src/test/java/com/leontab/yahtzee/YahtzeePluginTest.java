package com.leontab.yahtzee;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class YahtzeePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Sheet game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(YahtzeePlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("yahtzee");
        game = (Sheet) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void everyRowCountsInItsOwnWay() {
        assertEquals(6, Sheet.score(1, new int[]{2, 2, 2, 5, 1}));
        assertEquals(12, Sheet.score(6, new int[]{2, 2, 2, 5, 1}));
        assertEquals(0, Sheet.score(7, new int[]{2, 2, 2, 5, 1}));
        assertEquals(25, Sheet.score(8, new int[]{2, 2, 2, 5, 5}));
        assertEquals(30, Sheet.score(9, new int[]{3, 4, 5, 6, 1}));
        assertEquals(0, Sheet.score(10, new int[]{3, 4, 5, 6, 1}));
        assertEquals(40, Sheet.score(10, new int[]{2, 3, 4, 5, 6}));
        assertEquals(50, Sheet.score(11, new int[]{4, 4, 4, 4, 4}));
    }

    @Test
    void keptDiceStay() {
        int before = game.dice[0];
        game.click(player, 1, false);
        game.click(player, Sheet.THROW, false);
        game.click(player, Sheet.THROW, false);
        assertEquals(before, game.dice[0]);
        assertEquals(Material.BARRIER, game.getInventory().getItem(Sheet.THROW).getType());
    }

    @Test
    void thirteenRowsEndTheGame() {
        for (int row = 0; row < 13; row++) {
            assertNull(player.nextMessage());
            game.click(player, 18 + row, false);
        }
        assertTrue(player.nextMessage().startsWith("§aYour sheet is full"));
    }
}
