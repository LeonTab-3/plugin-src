package com.leontab.iceslide;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class IceSlidePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Lake game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(IceSlidePlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("iceslide");
        game = (Lake) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void everyLakeHasASolution() {
        assertTrue(game.shortest() >= 4);
    }

    @Test
    void youSlideToTheNextRock() {
        Arrays.fill(game.rocks, false);
        game.player = 0;
        game.goal = 32;
        game.rocks[6] = true;
        game.click(player, 1, false);
        assertEquals(5, game.player);
        game.rocks[41] = true;
        assertEquals(1, game.shortest());
        game.click(player, 10, false); // Neither the same row nor the same column
        assertEquals(5, game.player);
        game.click(player, 14, false);
        assertEquals("§aYou got there with 2 moves!", player.nextMessage());
    }
}
