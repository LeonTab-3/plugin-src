package com.leontab.pigdice;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PigDicePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;
    private Board board;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(PigDicePlugin.class);
        player = server.addPlayer("Player");
        other = server.addPlayer("Other");
        player.performCommand("pigdice Other");
        other.performCommand("pigdice accept");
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
    void onlyKeptPointsAreSafe() {
        board.roll(6);
        board.roll(5);
        board.click(player, Board.HOLD, false);
        assertEquals(11, board.points[0]);
        board.roll(6);
        board.roll(1);
        assertEquals(0, board.points[1]);
        board.click(other, Board.HOLD, false);
        assertEquals(0, board.turn);
    }

    @Test
    void fiftyPointsWin() {
        for (int i = 0; i < 9; i++) {
            board.roll(6);
        }
        board.click(player, Board.HOLD, false);
        assertEquals("§aPlayer wins!", other.nextMessage());
    }
}
