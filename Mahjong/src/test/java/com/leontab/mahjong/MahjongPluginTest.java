package com.leontab.mahjong;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MahjongPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Table game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(MahjongPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("mahjong");
        game = (Table) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void everyTileHasPartners() {
        Map<Material, Integer> count = new HashMap<>();
        for (Material tile : game.tiles) {
            count.merge(tile, 1, Integer::sum);
        }
        assertEquals(14, count.size());
        assertTrue(count.values().stream().allMatch(number -> number % 2 == 0));
        assertTrue(game.canMove());
        assertFalse(game.isFree(4));
    }

    @Test
    void onlyFreePairsGoAway() {
        Arrays.fill(game.tiles, null);
        game.tiles[0] = Material.EGG;
        game.tiles[1] = Material.BONE;
        game.tiles[2] = Material.EGG;
        game.tiles[20] = Material.BONE;
        game.click(player, 1, false);
        assertEquals(-1, game.chosen);
        game.click(player, 0, false);
        game.click(player, 20, false);
        assertEquals(20, game.chosen);
        game.click(player, 0, false);
        game.click(player, 2, false);
        assertNull(game.tiles[0]);
        game.click(player, 1, false);
        game.click(player, 20, false);
        assertEquals("§aThe table is empty. Well done!", player.nextMessage());
    }

    @Test
    void theEndIsNoticed() {
        Arrays.fill(game.tiles, null);
        game.tiles[0] = Material.EGG;
        game.tiles[1] = Material.EGG;
        game.tiles[18] = Material.BONE;
        game.tiles[19] = Material.APPLE;
        game.click(player, 0, false);
        game.click(player, 1, false);
        assertEquals("§cThere is no pair left. Try again with /mahjong.", player.nextMessage());
    }
}
