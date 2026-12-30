package com.leontab.simonsays;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimonSaysPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Simon game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(SimonSaysPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("simonsays");
        game = (Simon) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void repeat() {
        server.getScheduler().performTicks(12L * (game.row.size() + 1));
        for (int color : List.copyOf(game.row)) {
            game.click(player, 10 + 2 * color, false);
        }
    }

    @Test
    void theRowGetsLonger() {
        repeat();
        assertEquals(2, game.row.size());
        repeat();
        assertEquals(3, game.row.size());
        server.getScheduler().performTicks(100);
        game.click(player, 10 + 2 * ((game.row.get(0) + 1) % 4), false);
        assertEquals("§cWrong! §eYou repeated 2 colors.", player.nextMessage());
    }

    @Test
    void clicksWhileTheColorsAreShownDoNotCount() {
        game.click(player, 10 + 2 * ((game.row.get(0) + 1) % 4), false);
        assertNull(player.nextMessage());
    }
}
