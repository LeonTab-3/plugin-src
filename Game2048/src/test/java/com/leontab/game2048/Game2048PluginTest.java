package com.leontab.game2048;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Game2048PluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(Game2048Plugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void equalNumbersJoinOnce() {
        assertArrayEquals(new int[]{4, 4, 0, 0}, Grid.push(new int[]{2, 2, 2, 2}));
        assertArrayEquals(new int[]{4, 2, 0, 0}, Grid.push(new int[]{0, 2, 2, 2}));
        assertArrayEquals(new int[]{8, 4, 0, 0}, Grid.push(new int[]{8, 0, 2, 2}));
        assertArrayEquals(new int[]{2, 4, 2, 4}, Grid.push(new int[]{2, 4, 2, 4}));
    }

    @Test
    void joiningGivesPoints() {
        assertEquals(8, Grid.joined(new int[]{4, 4}, new int[]{8, 0}));
        assertEquals(4, Grid.joined(new int[]{2, 2, 8}, new int[]{4, 8, 0}));
    }

    @Test
    void theGameEndsWhenNothingMoves() {
        player.performCommand("2048");
        Grid grid = (Grid) player.getOpenInventory().getTopInventory().getHolder();
        grid.numbers = new int[]{0, 8, 16, 32, 64, 128, 256, 512, 16, 32, 64, 128, 256, 512, 1024, 8};
        grid.click(player, 24, false);
        assertTrue(player.nextMessage().startsWith("§eNo more moves"));
    }
}
