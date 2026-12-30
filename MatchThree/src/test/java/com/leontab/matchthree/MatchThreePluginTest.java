package com.leontab.matchthree;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MatchThreePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Gems game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(MatchThreePlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("matchthree");
        game = (Gems) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    /** No two gems next to each other are the same. */
    private void mix() {
        for (int i = 0; i < game.gems.length; i++) {
            game.gems[i] = (i % 9 + i / 9 * 2) % 5 + 1;
        }
    }

    @Test
    void itBeginsWithoutRows() {
        assertTrue(game.rows().isEmpty());
        assertTrue(game.hasMove());
    }

    @Test
    void onlyAGoodSwapCounts() {
        mix();
        assertTrue(game.rows().isEmpty());
        game.gems[0] = 6;
        game.gems[1] = 6;
        game.gems[11] = 6;
        game.click(player, 0, false);
        game.click(player, 9, false); // Makes no row
        assertEquals(20, game.movesLeft);
        assertEquals(6, game.gems[0]);
        game.click(player, 2, false);
        game.click(player, 11, false);
        assertEquals(19, game.movesLeft);
        assertTrue(game.rows().isEmpty());
    }

    @Test
    void afterTheLastMoveItIsOver() {
        game.movesLeft = 1;
        for (int i = 0; i < 53 && game.movesLeft > 0; i++) {
            game.click(player, i, false);
            if (i % 9 < 8) {
                game.click(player, i + 1, false);
            }
            if (game.movesLeft > 0 && i < 45) {
                game.click(player, i, false);
                game.click(player, i + 9, false);
            }
        }
        assertTrue(player.nextMessage().startsWith("§aNo moves left."));
    }
}
