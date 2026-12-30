package com.leontab.reversi;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReversiPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;
    private Board board;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ReversiPlugin.class);
        player = server.addPlayer("Player");
        other = server.addPlayer("Other");
        board = new Board(player, other);
        board.open(player);
        board.open(other);
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void piecesBetweenChange() {
        // Black plays above the white piece at column 2, row 2
        board.click(player, 9 + 1 + 2, false);
        assertEquals(4, board.count(0));
        assertEquals(1, board.count(1));
        assertEquals(Material.BLACK_CONCRETE, board.getInventory().getItem(2 * 9 + 1 + 2).getType());
    }

    @Test
    void wrongFieldsDoNothing() {
        board.click(player, 1, false);
        board.click(other, 9 + 1 + 3, false);
        assertEquals(2, board.count(0));
        assertEquals(2, board.count(1));
    }
}
