package com.leontab.nim;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NimPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;
    private Board board;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(NimPlugin.class);
        player = server.addPlayer("Player");
        other = server.addPlayer("Other");
        player.performCommand("nim Other");
        other.performCommand("nim accept");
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
    void aStickTakesItsNeighborsAway() {
        board.click(player, 29, false);
        assertEquals(2, board.sticks[3]);
        assertNull(board.getInventory().getItem(29));
        assertEquals(Material.STICK, board.getInventory().getItem(28).getType());
        board.click(player, 27, false);
        assertEquals(2, board.sticks[3]); // Not the turn of this player
    }

    @Test
    void theLastStickLoses() {
        board.click(player, 27, false);
        board.click(other, 18, false);
        board.click(player, 9, false);
        assertNull(player.nextMessage());
        board.click(other, 0, false);
        assertEquals("§aPlayer wins!", player.nextMessage());
    }
}
