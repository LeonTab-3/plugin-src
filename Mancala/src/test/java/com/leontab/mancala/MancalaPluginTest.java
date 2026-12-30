package com.leontab.mancala;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class MancalaPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;
    private Board board;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(MancalaPlugin.class);
        player = server.addPlayer("Player");
        other = server.addPlayer("Other");
        player.performCommand("mancala Other");
        other.performCommand("mancala accept");
        board = (Board) player.getOpenInventory().getTopInventory().getHolder();
        while (player.nextMessage() != null || other.nextMessage() != null) {
            // Only later messages count
        }
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void aSeedInTheStoreGivesAnotherTurn() {
        board.click(player, Board.slot(2), false);
        assertEquals(1, board.seeds[6]);
        assertEquals(5, board.seeds[3]);
        board.click(player, Board.slot(0), false);
        assertEquals(0, board.seeds[0]);
        board.click(player, Board.slot(1), false);
        assertNotEquals(0, board.seeds[1]); // Now it is the turn of the other one
    }

    @Test
    void aSeedInAnEmptyHoleTakesTheOtherSide() {
        board.seeds[0] = 1;
        board.seeds[1] = 0;
        board.click(player, Board.slot(0), false);
        assertEquals(5, board.seeds[6]);
        assertEquals(0, board.seeds[11]);
    }

    @Test
    void anEmptyRowEndsTheGame() {
        Arrays.fill(board.seeds, 0, 6, 0);
        board.seeds[5] = 1;
        board.click(player, Board.slot(5), false);
        assertEquals("§aOther wins! 1 to 24", player.nextMessage());
    }
}
