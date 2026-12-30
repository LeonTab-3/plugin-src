package com.leontab.checkers;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class CheckersPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;
    private Board board;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(CheckersPlugin.class);
        player = server.addPlayer("Player");
        other = server.addPlayer("Other");
        player.performCommand("checkers Other");
        other.performCommand("checkers accept");
        board = (Board) player.getOpenInventory().getTopInventory().getHolder();
        while (player.nextMessage() != null || other.nextMessage() != null) {
            // Only later messages count
        }
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void empty() {
        for (Board.Piece[] row : board.pieces) {
            Arrays.fill(row, null);
        }
    }

    private void play(PlayerMock who, int row, int column, int toRow, int toColumn) {
        board.click(who, Board.slot(row, column), false);
        board.click(who, Board.slot(toRow, toColumn), false);
    }

    @Test
    void piecesOnlyMoveForward() {
        play(player, 4, 1, 3, 2);
        assertNotNull(board.pieces[3][2]);
        play(other, 1, 0, 2, 1);
        play(player, 3, 2, 4, 1);
        assertNotNull(board.pieces[3][2]);
        assertNull(board.pieces[4][1]);
    }

    @Test
    void aJumpGoesOnAndMakesAKing() {
        empty();
        board.pieces[4][1] = new Board.Piece(0, false);
        board.pieces[3][2] = new Board.Piece(1, false);
        board.pieces[1][2] = new Board.Piece(1, false);
        play(player, 4, 1, 2, 3);
        assertNull(board.pieces[3][2]);
        assertNull(player.nextMessage());
        board.click(player, Board.slot(0, 1), false);
        assertTrue(board.pieces[0][1].isKing());
        assertEquals("§aPlayer wins!", player.nextMessage());
    }
}
