package com.leontab.floodit;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class FloodItPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Flood game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(FloodItPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("floodit");
        game = (Flood) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyTheConnectedAreaChanges() {
        game.fields = new int[54];
        Arrays.fill(game.fields, 1);
        game.fields[0] = 0;
        game.fields[1] = 0;
        game.fields[53] = 0;
        game.flood(2);
        assertEquals(2, game.fields[1]);
        assertEquals(1, game.fields[2]);
        assertEquals(0, game.fields[53]);
    }

    @Test
    void oneColorWins() {
        Arrays.fill(game.fields, 1);
        game.fields[0] = 0;
        game.click(player, 5, false);
        assertEquals("§aEverything has one color after 1 moves!", player.nextMessage());
    }
}
