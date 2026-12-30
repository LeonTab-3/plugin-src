package com.leontab.higherlower;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HigherLowerPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Numbers game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(HigherLowerPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("higherlower");
        game = (Numbers) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void oneMistakeEndsTheGame() {
        game.guess(player, true, 30);
        game.guess(player, false, 10);
        assertNull(player.nextMessage());
        game.guess(player, false, 11);
        assertEquals("§cIt was 11. §eYou were right 2 times.", player.nextMessage());
        player.nextMessage();
        game.guess(player, true, 40);
        assertEquals(11, game.number);
    }

    @Test
    void clicksWork() {
        game.click(player, 15, false);
        assertNotEquals(25, game.number);
    }
}
