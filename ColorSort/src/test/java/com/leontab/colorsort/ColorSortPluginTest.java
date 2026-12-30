package com.leontab.colorsort;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ColorSortPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Glasses game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ColorSortPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("colorsort");
        game = (Glasses) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyTheSameColorsGoTogether() {
        Deque<Integer> one = new ArrayDeque<>(List.of(1, 1, 2));
        Deque<Integer> two = new ArrayDeque<>(List.of(1, 3, 3));
        assertTrue(Glasses.pour(one, two));
        assertEquals(List.of(1, 2), List.copyOf(one)); // The glass is full now
        assertFalse(Glasses.pour(one, two));
        assertFalse(Glasses.pour(new ArrayDeque<>(List.of(4)), new ArrayDeque<>(List.of(2))));
    }

    @Test
    void theLastMoveEndsTheGame() {
        assertFalse(game.isSorted());
        game.glasses.forEach(Deque::clear);
        game.glasses.get(0).addAll(List.of(5, 5));
        game.glasses.get(1).addAll(List.of(5, 5));
        game.click(player, 0, false);
        game.click(player, 1, false);
        assertEquals("§aSorted with 1 moves!", player.nextMessage());
        assertEquals(Material.WHITE_CONCRETE, game.getInventory().getItem(1).getType());
    }
}
