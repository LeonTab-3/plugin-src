package com.leontab.flappybat;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class FlappyBatPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Cave game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(FlappyBatPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("flappybat");
        game = (Cave) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void gapsArePoints() {
        Arrays.fill(game.gaps, -1);
        game.gaps[3] = 1;
        game.step();
        assertEquals(3, game.height);
        assertEquals(1, game.passed);
        game.click(player, 40, false);
        assertEquals(1, game.height);
        assertFalse(game.finished);
    }

    @Test
    void wallsHurt() {
        Arrays.fill(game.gaps, -1);
        game.gaps[3] = 0;
        game.step();
        assertTrue(game.finished);
        assertEquals("§cOuch! §eYou passed 0 walls.", player.nextMessage());
    }

    @Test
    void theGroundTooAndTheWallsComeByThemselves() {
        server.getScheduler().performTicks(20 + 9 * 4);
        assertTrue(game.finished);
        assertEquals(6, game.height);
        assertTrue(IntStream.of(game.gaps).anyMatch(gap -> gap >= 0));
    }
}
