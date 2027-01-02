package com.leontab.pong;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PongPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;
    private Table table;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(PongPlugin.class);
        player = server.addPlayer("Player");
        other = server.addPlayer("Other");
        player.performCommand("pong Other");
        other.performCommand("pong accept");
        table = (Table) player.getOpenInventory().getTopInventory().getHolder();
        while (player.nextMessage() != null || other.nextMessage() != null) {
            // Only later messages count
        }
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void ball(int x, int y, int stepX, int stepY) {
        table.x = x;
        table.y = y;
        table.stepX = stepX;
        table.stepY = stepY;
    }

    @Test
    void thePaddleSendsTheBallBack() {
        ball(7, 1, 1, 1);
        table.step(); // The field behind is the upper part of the paddle
        assertEquals(-1, table.stepX);
        assertEquals(-1, table.stepY);
        assertEquals(7, table.x);
        table.step();
        assertEquals(6, table.x);
        assertEquals(1, table.y);
        assertNull(player.nextMessage());
    }

    @Test
    void wallsSendItBackToo() {
        ball(4, 0, 1, -1);
        table.step();
        assertEquals(1, table.y);
        assertEquals(1, table.stepY);
    }

    @Test
    void fivePointsWin() {
        for (int i = 0; i < 5; i++) {
            ball(1, 4, -1, 1);
            table.step();
        }
        assertEquals("§e0 : 1", player.nextMessage());
        assertTrue(table.finished);
        String last = null;
        for (String text = other.nextMessage(); text != null; text = other.nextMessage()) {
            last = text;
        }
        assertEquals("§aOther wins!", last);
    }

    @Test
    void everybodyMovesTheOwnPaddle() {
        table.click(player, 0, false);
        table.click(other, 53, false);
        table.click(other, 53, false);
        table.click(other, 53, false);
        assertEquals(1, table.paddles[0]);
        assertEquals(4, table.paddles[1]);
    }
}
