package com.leontab.gameoflife;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GameOfLifePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Life game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(GameOfLifePlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("gameoflife");
        game = (Life) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void aBlinkerBlinks() {
        for (int slot : new int[]{21, 22, 23}) {
            game.click(player, slot, false);
        }
        game.click(player, 45, false);
        assertEquals(Set.of(13, 22, 31), game.cells);
        game.click(player, 45, false);
        assertEquals(Set.of(21, 22, 23), game.cells);
        game.click(player, 46, false);
        assertEquals(Set.of(21, 22, 23), game.cells);
    }

    @Test
    void aSingleCellDies() {
        game.click(player, 0, false);
        game.click(player, 45, false);
        assertTrue(game.cells.isEmpty());
        assertEquals(Material.GRAY_STAINED_GLASS_PANE, game.getInventory().getItem(0).getType());
    }
}
