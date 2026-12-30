package com.leontab.dotsandboxes;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DotsAndBoxesPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;
    private Board board;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(DotsAndBoxesPlugin.class);
        player = server.addPlayer("Player");
        other = server.addPlayer("Other");
        player.performCommand("dotsandboxes Other");
        other.performCommand("dotsandboxes accept");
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
    void whoClosesTheBoxGoesOn() {
        board.click(player, 1, false);
        board.click(other, 9, false);
        board.click(player, 11, false);
        board.click(other, 19, false);
        assertEquals(Material.RED_CONCRETE, board.getInventory().getItem(10).getType());
        board.click(player, 3, false); // Not the turn of this player
        assertEquals(Material.WHITE_STAINED_GLASS_PANE, board.getInventory().getItem(3).getType());
        board.click(other, 3, false);
        assertEquals(Material.RED_STAINED_GLASS_PANE, board.getInventory().getItem(3).getType());
    }

    @Test
    void allBoxesEndTheGame() {
        for (int slot = 0; slot < 45; slot++) {
            board.click(player, slot, false);
            board.click(other, slot, false);
        }
        assertTrue(player.nextMessage().startsWith("§a"));
        assertNull(player.nextMessage());
    }
}
