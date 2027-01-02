package com.leontab.ludo;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class LudoPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;
    private Board board;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(LudoPlugin.class);
        player = server.addPlayer("Player");
        other = server.addPlayer("Other");
        player.performCommand("ludo Other");
        other.performCommand("ludo accept");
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
    void aSixBringsATokenOut() {
        board.roll(6);
        board.click(player, board.slotOf(0, 0), false);
        assertArrayEquals(new int[]{6, -1, -1}, board.tokens[0]);
        assertEquals(0, board.turn);
        board.roll(6);
        board.click(player, board.slotOf(0, 1), false);
        assertArrayEquals(new int[]{6, 0, -1}, board.tokens[0]);
        board.roll(3);
        board.click(player, board.slotOf(0, 2), false); // Needs a six
        assertEquals(-1, board.tokens[0][2]);
        board.click(player, 0, false);
        assertArrayEquals(new int[]{6, 3, -1}, board.tokens[0]);
        assertEquals(1, board.turn);
    }

    @Test
    void tokensAreHit() {
        board.tokens[0][0] = 10;
        board.roll(3);
        board.click(player, board.slotOf(0, 0), false);
        assertEquals(-1, board.tokens[1][0]);
        assertEquals("§cYour token has to go back.", other.nextMessage());
        board.roll(2);
        assertEquals("§eOther rolled 2 and cannot move.", player.nextMessage());
        assertEquals(0, board.turn);
    }

    @Test
    void theGoalHasToFit() {
        board.tokens[0][0] = Board.WAY;
        board.tokens[0][1] = Board.WAY;
        board.tokens[0][2] = 24;
        board.roll(3);
        assertEquals(1, board.turn);
        board.turn = 0;
        board.roll(2);
        player.nextMessage();
        board.click(player, board.slotOf(0, 2), false);
        assertTrue(board.finished);
        assertEquals("§aPlayer wins!", player.nextMessage());
    }

    @Test
    void theWayGoesAroundTheEdge() {
        Set<Integer> slots = new HashSet<>();
        for (int field = 0; field < Board.WAY; field++) {
            slots.add(Board.slotOfField(field));
        }
        assertEquals(Board.WAY, slots.size());
        assertEquals(53, Board.slotOfField(13));
        assertEquals(9, Board.slotOfField(25));
    }
}
