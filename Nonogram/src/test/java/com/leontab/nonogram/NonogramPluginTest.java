package com.leontab.nonogram;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NonogramPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Picture game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(NonogramPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("nonogram");
        game = (Picture) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void groupsAreCounted() {
        boolean[] picture = new boolean[25];
        for (int field : new int[]{0, 1, 3, 5, 24}) {
            picture[field] = true;
        }
        String[] numbers = Picture.wanted(picture);
        assertEquals("2 1", numbers[0]);
        assertEquals("1", numbers[1]);
        assertEquals("0", numbers[2]);
        assertEquals("2", numbers[5]);
        assertEquals("1", numbers[9]);
    }

    @Test
    void aClickFillsAField() {
        game.click(player, Picture.slot(7), false);
        assertTrue(game.filled[7]);
        assertEquals(Material.BLACK_CONCRETE, game.getInventory().getItem(Picture.slot(7)).getType());
        game.click(player, Picture.slot(7), true);
        assertFalse(game.filled[7]);
        assertEquals(Material.RED_STAINED_GLASS_PANE, game.getInventory().getItem(Picture.slot(7)).getType());
        game.click(player, 0, false);
        assertNull(player.nextMessage());
    }
}
