package com.leontab.snakesandladders;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SnakesAndLaddersPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;
    private Board board;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(SnakesAndLaddersPlugin.class);
        player = server.addPlayer("Player");
        other = server.addPlayer("Other");
        player.performCommand("snakesandladders Other");
        other.performCommand("snakesandladders accept");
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
    void laddersAndSnakesWork() {
        board.jumps.clear();
        board.jumps.put(3, 30);
        board.jumps.put(20, 2);
        board.roll(3);
        assertEquals(30, board.places[0]);
        assertEquals("§ePlayer rolled 3. A ladder!", other.nextMessage());
        board.places[1] = 15;
        board.roll(5);
        assertEquals(2, board.places[1]);
        player.nextMessage();
        assertEquals("§eOther rolled 5. A snake!", player.nextMessage());
    }

    @Test
    void theLastRollHasToFit() {
        board.places[0] = 50;
        board.roll(4);
        assertEquals(50, board.places[0]);
        assertEquals("§ePlayer rolled 4 and needs 3.", player.nextMessage());
        board.turn = 0;
        board.roll(3);
        player.nextMessage();
        assertEquals("§aPlayer wins!", player.nextMessage());
    }

    @Test
    void theBoardIsFair() {
        assertEquals(8, board.jumps.size());
        assertEquals(4, board.jumps.entrySet().stream().filter(jump -> jump.getValue() > jump.getKey()).count());
        assertEquals(45, Board.slotOf(0));
        assertEquals(44, Board.slotOf(9));
        assertEquals(0, Board.slotOf(Board.LAST));
        board.click(other, 0, false); // Not the turn of this player
        assertEquals(0, board.places[1]);
        board.click(player, 0, false);
        assertEquals(1, board.turn);
    }
}
