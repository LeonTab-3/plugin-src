package com.leontab.gomoku;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GomokuPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;
    private Board board;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(GomokuPlugin.class);
        player = server.addPlayer("Player");
        other = server.addPlayer("Other");
        board = new Board(player, other);
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void play(int... slots) {
        for (int i = 0; i < slots.length; i++) {
            board.click(i % 2 == 0 ? player : other, slots[i], false);
        }
    }

    @Test
    void fiveInARowWin() {
        play(10, 0, 11, 1, 12, 2, 13, 3);
        assertNull(player.nextMessage());
        board.click(player, 14, false);
        assertEquals("§aPlayer has five in a row and wins!", player.nextMessage());
    }

    @Test
    void rowsDoNotGoAroundTheCorner() {
        play(6, 30, 7, 32, 8, 34, 9, 50, 10);
        assertNull(player.nextMessage());
    }
}
