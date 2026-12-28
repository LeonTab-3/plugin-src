package com.leontab.tictactoe;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TicTacToePluginTest {

    private ServerMock server;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(TicTacToePlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        alice.performCommand("tictactoe Bob");
        bob.performCommand("tictactoe accept");
        drainMessages(alice);
        drainMessages(bob);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private static void drainMessages(PlayerMock player) {
        while (player.nextMessage() != null) {
            // Only empties the list
        }
    }

    private Material at(int slot) {
        return alice.getOpenInventory().getTopInventory().getItem(slot).getType();
    }

    @Test
    void playersTakeTurns() {
        bob.simulateInventoryClick(4);
        assertEquals(Material.WHITE_STAINED_GLASS_PANE, at(4));
        assertTrue(alice.simulateInventoryClick(4).isCancelled());
        assertEquals(Material.RED_CONCRETE, at(4));
        alice.simulateInventoryClick(3);
        assertEquals(Material.WHITE_STAINED_GLASS_PANE, at(3));
        bob.simulateInventoryClick(4); // Taken
        assertEquals(Material.RED_CONCRETE, at(4));
        bob.simulateInventoryClick(3);
        assertEquals(Material.BLUE_CONCRETE, at(3));
    }

    @Test
    void threeInARowWin() {
        alice.simulateInventoryClick(3);
        bob.simulateInventoryClick(12);
        alice.simulateInventoryClick(4);
        bob.simulateInventoryClick(13);
        assertNull(bob.nextMessage());
        alice.simulateInventoryClick(5);
        assertEquals("§6Alice won!", bob.nextMessage());
        bob.simulateInventoryClick(14); // Too late
        assertEquals(Material.WHITE_STAINED_GLASS_PANE, at(14));
    }

    @Test
    void closingTheMenuEndsTheGame() {
        alice.closeInventory();
        assertEquals("§eAlice left the game.", bob.nextMessage());
    }

    @Test
    void fullBoardsHaveNoWinner() {
        Board board = new Board();
        for (int field : new int[]{0, 1, 2, 4, 3, 5, 7, 6, 8}) {
            assertFalse(board.isFull());
            assertTrue(board.play(field));
            assertEquals(0, board.winner());
        }
        assertTrue(board.isFull());
    }
}
