package com.leontab.breakout;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class BreakoutPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Wall game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(BreakoutPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("breakout");
        game = (Wall) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void ball(int x, int y, int stepX, int stepY) {
        game.x = x;
        game.y = y;
        game.stepX = stepX;
        game.stepY = stepY;
    }

    @Test
    void bricksBreak() {
        ball(3, 2, 1, -1);
        game.step();
        assertFalse(game.bricks[1][4]);
        assertEquals(1, game.broken);
        assertEquals(1, game.stepY);
        assertEquals(2, game.y);
    }

    @Test
    void thePaddleSavesTheBall() {
        game.click(player, 8, false);
        assertEquals(7, game.paddle);
        ball(5, 4, 1, 1);
        game.step();
        assertEquals(-1, game.stepY);
        assertEquals(-1, game.stepX); // It hit the left end
        assertFalse(game.finished);
        game.click(player, 0, false);
        ball(5, 4, 1, 1);
        game.step();
        assertTrue(game.finished);
        assertEquals("§cThe ball is gone! §eYou broke 0 bricks.", player.nextMessage());
    }

    @Test
    void newBricksComeAfterTheLastOne() {
        for (boolean[] row : game.bricks) {
            Arrays.fill(row, false);
        }
        game.bricks[1][4] = true;
        game.broken = 17;
        ball(3, 2, 1, -1);
        game.step();
        assertTrue(game.bricks[0][0]);
        assertTrue(game.bricks[1][4]);
    }
}
