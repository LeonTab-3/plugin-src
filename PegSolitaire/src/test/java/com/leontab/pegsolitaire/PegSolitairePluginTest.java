package com.leontab.pegsolitaire;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PegSolitairePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Pegs game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(PegSolitairePlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("pegsolitaire");
        game = (Pegs) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void aJumpRemovesThePegBetween() {
        assertEquals(14, game.pegs.size());
        game.click(player, 20, false);
        game.click(player, 4, false);
        assertEquals(13, game.pegs.size());
        assertFalse(game.pegs.contains(12));
        assertTrue(game.pegs.contains(4));
        game.click(player, 36, false);
        game.click(player, 12, false); // Too far away
        assertEquals(13, game.pegs.size());
    }

    @Test
    void onePegIsPerfect() {
        game.pegs.clear();
        game.pegs.addAll(List.of(36, 38));
        game.click(player, 36, false);
        game.click(player, 40, false);
        assertEquals("§aPerfect! Only one peg is left.", player.nextMessage());
    }
}
