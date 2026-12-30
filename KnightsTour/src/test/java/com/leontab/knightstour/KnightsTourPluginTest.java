package com.leontab.knightstour;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KnightsTourPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Tour game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(KnightsTourPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("knightstour");
        game = (Tour) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyKnightMovesCount() {
        game.click(player, Tour.slot(0), false);
        game.click(player, Tour.slot(7), false);
        assertEquals(1, game.count);
        game.click(player, Tour.slot(8), false);
        assertEquals(2, game.count);
        game.click(player, Tour.slot(0), false); // Already visited
        assertEquals(2, game.count);
    }

    @Test
    void aStuckKnightEndsTheTour() {
        game.click(player, Tour.slot(8), false);
        game.visits[13] = 1;
        game.click(player, Tour.slot(0), false);
        assertEquals("§eThe knight is stuck after 2 fields.", player.nextMessage());
        assertEquals("§6This is your new record!", player.nextMessage());
    }
}
