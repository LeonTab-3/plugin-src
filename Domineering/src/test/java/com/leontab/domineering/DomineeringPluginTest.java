package com.leontab.domineering;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DomineeringPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;
    private Board board;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(DomineeringPlugin.class);
        player = server.addPlayer("Player");
        other = server.addPlayer("Other");
        player.performCommand("domineering Other");
        other.performCommand("domineering accept");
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
    void tilesNeedRoom() {
        player.simulateInventoryClick(0);
        assertEquals(Material.RED_CONCRETE, board.getInventory().getItem(9).getType());
        other.simulateInventoryClick(0);
        other.simulateInventoryClick(5);
        assertEquals(1, board.turn);
        other.simulateInventoryClick(4);
        assertEquals(0, board.turn);
        assertFalse(board.fits(0, 45));
        assertTrue(board.fits(0, 36));
    }

    @Test
    void withoutRoomTheGameIsOver() {
        for (int slot = 0; slot < 54; slot++) {
            if (slot % 9 < 6 && slot > 9) {
                board.set(slot, Material.STONE, "Full");
            }
        }
        player.simulateInventoryClick(0);
        other.simulateInventoryClick(1);
        assertTrue(board.finished);
        assertEquals("§aOther wins!", player.nextMessage());
    }
}
