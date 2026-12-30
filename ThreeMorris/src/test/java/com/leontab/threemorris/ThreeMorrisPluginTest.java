package com.leontab.threemorris;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ThreeMorrisPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;
    private Board board;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ThreeMorrisPlugin.class);
        player = server.addPlayer("Player");
        other = server.addPlayer("Other");
        player.performCommand("threemorris Other");
        other.performCommand("threemorris accept");
        board = (Board) player.getOpenInventory().getTopInventory().getHolder();
        while (player.nextMessage() != null || other.nextMessage() != null) {
            // Only later messages count
        }
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void put(int... fields) {
        for (int i = 0; i < fields.length; i++) {
            board.click(i % 2 == 0 ? player : other, Board.slot(fields[i]), false);
        }
    }

    @Test
    void threeInARowWin() {
        put(0, 3, 1, 4);
        assertNull(player.nextMessage());
        put(2);
        assertEquals("§aPlayer wins!", player.nextMessage());
    }

    @Test
    void laterTheStonesMove() {
        put(0, 3, 1, 4, 8, 2);
        board.click(player, Board.slot(5), false); // No fourth stone
        assertEquals(Material.WHITE_STAINED_GLASS_PANE, board.getInventory().getItem(Board.slot(5)).getType());
        board.click(player, Board.slot(8), false);
        board.click(player, Board.slot(5), false);
        assertEquals(Material.BLUE_CONCRETE, board.getInventory().getItem(Board.slot(5)).getType());
        assertEquals(Material.WHITE_STAINED_GLASS_PANE, board.getInventory().getItem(Board.slot(8)).getType());
    }
}
