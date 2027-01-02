package com.leontab.cardgolf;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CardGolfPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Cards game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(CardGolfPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("cardgolf");
        game = (Cards) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void neighborsFit() {
        assertTrue(Cards.fits(3, 4 + 13));
        assertTrue(Cards.fits(0, 12 + 39)); // Ace and king
        assertFalse(Cards.fits(3, 3 + 13));
        assertFalse(Cards.fits(3, 5));
    }

    @Test
    void onlyTheLowestCardCanBeTaken() {
        game.columns.get(0).set(3, 7);
        game.columns.get(0).set(4, 7);
        game.open = 8;
        game.click(player, 3 * 9 + 1, false);
        assertEquals(0, game.taken);
        game.click(player, 4 * 9 + 1, false);
        assertEquals(1, game.taken);
        assertEquals(7, game.open);
        assertEquals(4, game.columns.get(0).size());
    }

    @Test
    void theGameEndsWithoutCards() {
        for (int i = 0; i < 16; i++) {
            assertFalse(game.finished);
            if (game.pile.size() == 1) {
                game.columns.forEach(cards -> cards.set(4, 5));
                game.pile.set(0, 10);
            }
            game.click(player, Cards.PILE, false);
        }
        assertTrue(game.finished);
        assertEquals("§eNothing fits any more. You took 0 cards.", player.nextMessage());
    }
}
