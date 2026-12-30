package com.leontab.isolation;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IsolationPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;
    private Board board;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(IsolationPlugin.class);
        player = server.addPlayer("Player");
        other = server.addPlayer("Other");
        player.performCommand("isolation Other");
        other.performCommand("isolation accept");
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
    void theOldFieldBreaks() {
        board.click(player, 31, false); // Too far away
        assertEquals(49, board.at[0]);
        board.click(player, 40, false);
        assertEquals(40, board.at[0]);
        assertNull(board.getInventory().getItem(49));
        board.click(other, 13, false);
        board.click(player, 49, false); // Broken
        assertEquals(40, board.at[0]);
    }

    @Test
    void whoIsStuckLoses() {
        for (int slot : new int[]{3, 5, 12, 13, 14}) {
            board.broken[slot] = true;
        }
        board.click(player, 40, false);
        assertEquals("§aPlayer wins!", other.nextMessage());
    }
}
