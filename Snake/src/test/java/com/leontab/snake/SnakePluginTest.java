package com.leontab.snake;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SnakePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(SnakePlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("snake");
        game = (Game) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void applesMakeItLonger() {
        game.apple = 21;
        game.step();
        assertEquals(List.of(21, 20, 19), List.copyOf(game.snake));
        game.apple = 0;
        game.step();
        assertEquals(List.of(22, 21, 20), List.copyOf(game.snake));
    }

    @Test
    void clicksTurnTheSnake() {
        game.apple = 53;
        game.click(player, 2, false);
        game.step();
        assertEquals(11, game.snake.getFirst());
        game.step();
        assertEquals(2, game.snake.getFirst());
        game.step();
        assertTrue(player.nextMessage().contains("Your snake was"));
    }
}
