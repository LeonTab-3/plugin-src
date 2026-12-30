package com.leontab.samegame;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class SameGamePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Field game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(SameGamePlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("samegame");
        game = (Field) player.getOpenInventory().getTopInventory().getHolder();
        Arrays.fill(game.blocks, 0);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void blocksFallAndColumnsClose() {
        game.blocks[45] = 1;
        game.blocks[36] = 1;
        game.blocks[46] = 2;
        game.blocks[37] = 1;
        game.blocks[28] = 2;
        assertEquals(3, game.group(45).size());
        game.click(player, 45, false);
        assertEquals(2, game.blocks[45]);
        assertEquals(2, game.blocks[36]);
        assertEquals(0, game.blocks[46]);
        assertNull(player.nextMessage());
    }

    @Test
    void anEmptyFieldGivesMore() {
        game.blocks[45] = 3;
        game.click(player, 45, false);
        assertEquals(3, game.blocks[45]); // One block alone is no group
        game.blocks[46] = 3;
        game.click(player, 46, false);
        assertEquals("§aThe field is empty! You have 204 points.", player.nextMessage());
    }
}
