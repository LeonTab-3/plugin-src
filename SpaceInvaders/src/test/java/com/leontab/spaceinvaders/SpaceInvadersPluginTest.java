package com.leontab.spaceinvaders;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SpaceInvadersPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Space game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(SpaceInvadersPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("spaceinvaders");
        game = (Space) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theLaserHitsTheLowestAlien() {
        game.click(player, 3, false);
        assertEquals(1, game.points);
        assertFalse(game.aliens.contains(12));
        assertTrue(game.aliens.contains(3));
        game.click(player, 3, false); // Still loading
        assertEquals(1, game.points);
        server.getScheduler().performTicks(8);
        game.click(player, 3, false);
        assertEquals(2, game.points);
    }

    @Test
    void theAliensGoDownAtTheEdge() {
        game.aliens.clear();
        game.aliens.add(7);
        game.march();
        assertEquals(Set.of(8), game.aliens);
        game.march();
        assertEquals(Set.of(17), game.aliens);
        game.march();
        assertEquals(Set.of(16), game.aliens);
    }

    @Test
    void theGroundEndsTheGame() {
        game.aliens.clear();
        game.aliens.add(44);
        game.march();
        assertTrue(game.finished);
        assertEquals("§cThe aliens have landed! You have 0 points.", player.nextMessage());
    }
}
