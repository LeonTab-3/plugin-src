package com.leontab.blockstack;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlockStackPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Stack game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(BlockStackPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("blockstack");
        game = (Stack) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void fourTurnsAreAFullCircle() {
        int[][] shape = {{0, 0}, {0, 1}, {0, 2}, {1, 1}};
        int[][] turned = Stack.turn(shape);
        assertArrayEquals(new int[]{2, 0}, turned[0]);
        assertArrayEquals(new int[]{0, 0}, turned[2]);
        assertArrayEquals(new int[]{1, 1}, turned[3]);
    }

    @Test
    void fullColumnsDisappear() {
        for (int lane = 0; lane < 5; lane++) {
            if (lane != 1) {
                game.fields[8][lane] = Material.STONE;
            }
        }
        game.fields[7][0] = Material.DIRT;
        game.start(5);
        game.click(player, 52, false);
        game.step(player);
        assertEquals(Material.DIRT, game.fields[8][0]);
        assertNull(game.fields[8][1]);
        assertNull(game.fields[7][0]);
    }
}
