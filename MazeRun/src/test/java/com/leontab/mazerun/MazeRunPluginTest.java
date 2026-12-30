package com.leontab.mazerun;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class MazeRunPluginTest {

    private ServerMock server;
    private MazeRunPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MazeRunPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "mazerun.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("mazerun");
        friend.performCommand("mazerun");
        player.performCommand("mazerun start");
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
    void everyRoomCanBeReached() {
        boolean[][] walls = Game.generate(7, new Random(5));
        int open = 0;
        for (boolean[] row : walls) {
            for (boolean wall : row) {
                open += wall ? 0 : 1;
            }
        }
        // 49 rooms and 48 ways between them
        assertEquals(97, open);
        assertFalse(walls[7][7]);
        assertTrue(walls[0][3] && walls[14][3]);
    }

    @Test
    void theGoldWins() {
        assertEquals(Material.GOLD_BLOCK, game.goal().getBlock().getType());
        friend.setLocation(game.goal().add(0.5, 1, 0.5));
        server.getScheduler().performTicks(20);
        assertTrue(heard(player).contains("§6Friend won Maze Run!"));
    }
}
