package com.leontab.minichess;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MiniChessPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;
    private Board board;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(MiniChessPlugin.class);
        player = server.addPlayer("Player");
        other = server.addPlayer("Other");
        player.performCommand("minichess Other");
        other.performCommand("minichess accept");
        board = (Board) player.getOpenInventory().getTopInventory().getHolder();
        while (player.nextMessage() != null || other.nextMessage() != null) {
            // Only later messages count
        }
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void play(PlayerMock who, int row, int column, int toRow, int toColumn) {
        board.click(who, Board.slot(row, column), false);
        board.click(who, Board.slot(toRow, toColumn), false);
    }

    @Test
    void everyPieceHasItsOwnWay() {
        assertTrue(board.canGo(4, 0, 3, 0));
        assertFalse(board.canGo(4, 0, 2, 0));
        assertFalse(board.canGo(4, 0, 3, 1)); // Pawns only take diagonally
        assertTrue(board.canGo(5, 1, 3, 2));
        assertFalse(board.canGo(5, 0, 3, 0)); // The own pawn is in the way
        assertFalse(board.canGo(5, 3, 4, 3));
    }

    @Test
    void theKingIsCaught() {
        board.pieces[1][3] = null;
        board.pieces[2][3] = new Board.Piece(0, Board.Kind.ROOK);
        play(player, 2, 3, 0, 3);
        assertEquals("§aPlayer wins!", player.nextMessage());
        assertEquals("§aPlayer wins!", other.nextMessage());
    }

    @Test
    void aPawnBecomesAQueen() {
        board.pieces[1][0] = new Board.Piece(0, Board.Kind.PAWN);
        play(player, 1, 0, 0, 1);
        assertEquals(Board.Kind.QUEEN, board.pieces[0][1].kind());
        play(other, 1, 2, 2, 2);
        assertEquals(1, board.pieces[2][2].owner());
    }
}
