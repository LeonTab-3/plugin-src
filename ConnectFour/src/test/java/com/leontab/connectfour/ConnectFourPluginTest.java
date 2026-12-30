package com.leontab.connectfour;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConnectFourPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;
    private Board board;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ConnectFourPlugin.class);
        player = server.addPlayer("Player");
        other = server.addPlayer("Other");
        player.performCommand("connectfour Other");
        other.performCommand("connectfour accept");
        board = (Board) player.getOpenInventory().getTopInventory().getHolder();
        player.nextMessage();
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void fourUpwardsWin() {
        for (int i = 0; i < 3; i++) {
            board.click(player, 0, false);
            board.click(other, 1, false);
        }
        assertNull(player.nextMessage());
        board.click(player, 0, false);
        assertEquals("§aPlayer has four in a row and wins!", player.nextMessage());
        assertEquals(Material.RED_CONCRETE, board.getInventory().getItem(18).getType());
    }

    @Test
    void fourDiagonallyWin() {
        int[] columns = {0, 1, 1, 2, 2, 3, 2, 3, 3, 8, 3};
        for (int i = 0; i < columns.length; i++) {
            assertNull(player.nextMessage());
            board.click(i % 2 == 0 ? player : other, columns[i], false);
        }
        assertEquals("§aPlayer has four in a row and wins!", player.nextMessage());
    }

    @Test
    void nobodyPlaysTwice() {
        board.click(player, 0, false);
        board.click(player, 0, false);
        assertNull(board.getInventory().getItem(36));
        other.closeInventory();
        assertEquals("§cOther left the game.", player.nextMessage());
    }
}
