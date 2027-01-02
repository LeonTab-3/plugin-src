package com.leontab.mazemunch;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class MazeMunchPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Maze game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(MazeMunchPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("mazemunch");
        game = (Maze) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void thePlayerRunsAndEats() {
        game.click(player, Maze.START + 3, false);
        game.step();
        assertEquals(Maze.START + 1, game.place);
        assertEquals(1, game.eaten);
        // There is a wall, so it goes on until the way is free
        game.click(player, Maze.START + 10, false);
        assertEquals(2, game.wanted);
        game.step();
        assertEquals(Maze.START + 2, game.place);
    }

    @Test
    void wallsAndEdgesStopEverybody() {
        assertEquals(-1, Maze.next(0, 3));
        assertEquals(-1, Maze.next(8, 1));
        assertEquals(-1, Maze.next(1, 2));
        assertEquals(9, Maze.next(0, 2));
        assertEquals(-1, Maze.next(0, 0));
    }

    @Test
    void ghostsEndTheGame() {
        game.ghosts[0] = Maze.START + 1;
        game.click(player, Maze.START + 3, false);
        game.step();
        assertTrue(game.finished);
        assertEquals("§cCaught! §eYou ate 1 dots.", player.nextMessage());
    }

    @Test
    void aNewRoundBegins() {
        Arrays.fill(game.dots, false);
        game.step();
        assertEquals(2, game.round);
        assertEquals("§aRound 2!", player.nextMessage());
    }
}
