package com.leontab.frogger;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class FroggerPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Road game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(FroggerPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("frogger");
        game = (Road) player.getOpenInventory().getTopInventory().getHolder();
        for (boolean[] lane : game.cars) {
            Arrays.fill(lane, false);
        }
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void fourLanesAreACrossing() {
        for (int slot = 40; slot >= 4; slot -= 9) {
            game.click(player, slot, false);
        }
        assertEquals(1, game.crossings);
        assertEquals(49, game.frog);
        game.click(player, 31, false); // Too far away
        assertEquals(49, game.frog);
    }

    @Test
    void aCarEndsTheGame() {
        game.cars[3][5] = true;
        game.click(player, 40, false);
        assertFalse(game.finished);
        game.drive();
        assertTrue(game.finished);
        assertEquals("§cSplat! You crossed the road 0 times.", player.nextMessage());
        game.click(player, 49, false);
        assertEquals(40, game.frog);
    }

    @Test
    void theCarsDriveAlone() {
        game.cars[0][0] = true;
        server.getScheduler().performTicks(25);
        assertTrue(game.cars[0][1]);
        assertFalse(game.cars[0][0]);
    }
}
