package com.leontab.slidepuzzle;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SlidePuzzlePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Puzzle puzzle;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(SlidePuzzlePlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("slidepuzzle");
        puzzle = (Puzzle) player.getOpenInventory().getTopInventory().getHolder();
        System.arraycopy(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 0, 15}, 0, puzzle.tiles, 0, 16);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyTilesNextToTheGapMove() {
        assertFalse(puzzle.slide(0));
        assertFalse(puzzle.slide(11));
        assertFalse(puzzle.slide(9));
        assertTrue(puzzle.slide(10));
        assertEquals(11, puzzle.tiles[14]);
    }

    @Test
    void theRightOrderWins() {
        assertFalse(puzzle.isSolved());
        puzzle.click(player, 32, false);
        assertTrue(puzzle.isSolved());
        assertEquals("§aSolved with 1 moves!", player.nextMessage());
    }
}
