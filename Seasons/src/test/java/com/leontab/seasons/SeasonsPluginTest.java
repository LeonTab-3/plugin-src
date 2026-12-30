package com.leontab.seasons;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SeasonsPluginTest {

    private ServerMock server;
    private SeasonsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SeasonsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void seasonsChange() {
        assertEquals(SeasonsPlugin.Season.SPRING, plugin.seasonAt(0));
        assertEquals(SeasonsPlugin.Season.SPRING, plugin.seasonAt(239_999));
        assertEquals(SeasonsPlugin.Season.SUMMER, plugin.seasonAt(240_000));
        assertEquals(SeasonsPlugin.Season.WINTER, plugin.seasonAt(900_000));
        assertEquals(SeasonsPlugin.Season.SPRING, plugin.seasonAt(960_000));
    }

    @Test
    void theCommandCountsDays() {
        player.getWorld().setFullTime(24_000 * 13);
        player.performCommand("season");
        assertEquals("§eIt is summer. The next season comes in 7 days.", player.nextMessage());
    }
}
