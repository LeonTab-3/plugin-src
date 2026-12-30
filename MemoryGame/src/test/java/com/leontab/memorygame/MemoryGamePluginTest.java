package com.leontab.memorygame;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MemoryGamePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Cards game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(MemoryGamePlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("memory");
        game = (Cards) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Material shown(int slot) {
        return game.getInventory().getItem(slot).getType();
    }

    @Test
    void differentCardsHideAgain() {
        int other = 1;
        while (game.cards.get(other) == game.cards.get(0)) {
            other++;
        }
        game.click(player, 0, false);
        game.click(player, other, false);
        assertEquals(game.cards.get(0), shown(0));
        server.getScheduler().performTicks(20);
        assertEquals(Material.BLUE_STAINED_GLASS_PANE, shown(0));
        assertEquals(Material.BLUE_STAINED_GLASS_PANE, shown(other));
    }

    @Test
    void allPairsFinishTheGame() {
        for (int slot = 0; slot < game.cards.size(); slot++) {
            int same = game.cards.lastIndexOf(game.cards.get(slot));
            if (same > slot) {
                game.click(player, slot, false);
                game.click(player, same, false);
            }
        }
        assertEquals("§aYou found all pairs with 18 tries!", player.nextMessage());
    }
}
