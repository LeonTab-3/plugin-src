package com.leontab.videopoker;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VideoPokerPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Hand game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(VideoPokerPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("videopoker");
        game = (Hand) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void handsAreRecognized() {
        assertEquals(Hand.Rank.ROYAL_FLUSH, Hand.rank(new int[]{8, 9, 10, 11, 12}));
        assertEquals(Hand.Rank.STRAIGHT_FLUSH, Hand.rank(new int[]{12, 0, 1, 2, 3}));
        assertEquals(Hand.Rank.STRAIGHT, Hand.rank(new int[]{13, 1, 2, 3, 4}));
        assertEquals(Hand.Rank.FLUSH, Hand.rank(new int[]{0, 2, 4, 6, 8}));
        assertEquals(Hand.Rank.FULL_HOUSE, Hand.rank(new int[]{0, 13, 26, 1, 14}));
        assertEquals(Hand.Rank.TWO_PAIRS, Hand.rank(new int[]{0, 13, 1, 14, 5}));
        assertEquals(Hand.Rank.JACKS_OR_BETTER, Hand.rank(new int[]{9, 22, 1, 2, 3}));
        assertEquals(Hand.Rank.NOTHING, Hand.rank(new int[]{0, 13, 2, 3, 4})); // Only a pair of twos
    }

    @Test
    void aRoundCostsADiamond() {
        game.click(player, Hand.BUTTON, false);
        assertEquals("§cYou need 1 diamonds.", player.nextMessage());
        player.getInventory().addItem(new ItemStack(Material.DIAMOND));
        game.click(player, Hand.BUTTON, false);
        assertFalse(player.getInventory().contains(Material.DIAMOND));
        assertTrue(game.isPlaying);
    }

    @Test
    void keptCardsStay() {
        player.getInventory().addItem(new ItemStack(Material.DIAMOND));
        game.click(player, Hand.BUTTON, false);
        int[] before = game.cards.clone();
        for (int slot = 11; slot < 16; slot++) {
            game.click(player, slot, false);
        }
        game.click(player, Hand.BUTTON, false);
        assertArrayEquals(before, game.cards);
        assertFalse(game.isPlaying);
    }
}
