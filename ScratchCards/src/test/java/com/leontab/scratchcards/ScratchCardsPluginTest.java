package com.leontab.scratchcards;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScratchCardsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ScratchCardsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyTheWinnerIsThereThreeTimes() {
        for (int winner = -1; winner < 4; winner++) {
            int[] counts = new int[4];
            for (int picture : Card.create(winner)) {
                if (picture >= 0) {
                    counts[picture]++;
                }
            }
            for (int picture = 0; picture < 4; picture++) {
                assertEquals(picture == winner ? 3 : 2, counts[picture]);
            }
        }
    }

    @Test
    void thePrizeIsPaidOnce() {
        Card card = new Card(List.of(2, 5, 12, 40), 3);
        card.open(player);
        for (int slot = 0; slot < 27; slot++) {
            card.click(player, slot, false);
        }
        assertEquals("§aYou win 40 diamonds!", player.nextMessage());
        player.closeInventory();
        assertNull(player.nextMessage());
        assertTrue(player.getInventory().contains(Material.DIAMOND, 40));
    }

    @Test
    void aCardCostsDiamonds() {
        player.performCommand("scratchcard");
        assertEquals("§cYou need 2 diamonds.", player.nextMessage());
    }
}
