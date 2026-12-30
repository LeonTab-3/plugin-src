package com.leontab.minigolf;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class MiniGolfPluginTest {

    private ServerMock server;
    private MiniGolfPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MiniGolfPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "minigolf.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("minigolf");
        friend.performCommand("minigolf");
        player.performCommand("minigolf start");
        game = plugin.game;
        heard(player);
        heard(friend);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private static List<String> heard(PlayerMock who) {
        List<String> texts = new ArrayList<>();
        for (String text = who.nextMessage(); text != null; text = who.nextMessage()) {
            texts.add(text);
        }
        return texts;
    }

    @Test
    void theBallBouncesAndStops() {
        Game.Ball ball = new Game.Ball();
        boolean[][] empty = new boolean[Game.WIDTH][Game.LENGTH];
        ball.speedX = 1;
        for (int i = 0; i < 400; i++) {
            Game.move(ball, empty);
            assertTrue(ball.x >= 0 && ball.x < Game.WIDTH);
        }
        assertEquals(0, ball.speedX);
        assertEquals(2.5, ball.z);
    }

    @Test
    void theHoleCatchesSlowBalls() {
        Game.Ball ball = new Game.Ball();
        ball.z = Game.LENGTH - 6;
        ball.speedZ = 0.2;
        boolean isIn = false;
        for (int i = 0; i < 100 && !isIn; i++) {
            isIn = Game.move(ball, new boolean[Game.WIDTH][Game.LENGTH]);
        }
        assertTrue(isIn);
    }

    @Test
    void aRollingBallCannotBeHit() {
        game.stroke(player, new Vector(0, 0, -1), 0.2);
        server.getScheduler().performTicks(5);
        game.stroke(player, new Vector(0, 0, 1), 1);
        server.getScheduler().performTicks(200);
        assertEquals(List.of(), heard(friend));
    }

    @Test
    void everyCourseHasAWay() {
        for (int seed = 0; seed < 50; seed++) {
            boolean[][] walls = Game.course(new Random(seed));
            for (int z = 0; z < Game.LENGTH; z++) {
                int free = 0;
                for (int x = 0; x < Game.WIDTH; x++) {
                    free += walls[x][z] ? 0 : 1;
                }
                assertTrue(free >= 3);
            }
        }
    }
}
