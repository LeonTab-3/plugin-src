package com.leontab.prestige;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.attribute.Attribute;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrestigePluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(PrestigePlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void aStarCostsAllLevels() {
        player.setLevel(49);
        player.performCommand("prestige confirm");
        assertEquals("§cYou need level 50 for the next star.", player.nextMessage());
        player.setLevel(55);
        player.performCommand("prestige");
        assertEquals("§eThe next star takes all your levels. Use /prestige confirm.", player.nextMessage());
        player.performCommand("prestige confirm");
        assertEquals("§6Player has 1 star now!", player.nextMessage());
        assertEquals(0, player.getLevel());
        assertEquals(2, player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getModifiers().iterator().next().getAmount());
        player.setLevel(59);
        player.performCommand("prestige");
        assertEquals("§cYou need level 60 for the next star.", player.nextMessage());
    }

    @Test
    void fiveStarsAreTheEnd() {
        for (int i = 0; i < 5; i++) {
            player.setLevel(200);
            player.performCommand("prestige confirm");
            assertTrue(player.nextMessage().endsWith(" now!"));
        }
        player.setLevel(200);
        player.performCommand("prestige confirm");
        assertEquals("§6You already have all stars.", player.nextMessage());
        assertEquals(200, player.getLevel());
        assertEquals(1, player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getModifiers().size());
        assertEquals(10,
                player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getModifiers().iterator().next().getAmount());
    }
}
