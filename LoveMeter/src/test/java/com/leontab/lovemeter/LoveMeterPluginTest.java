package com.leontab.lovemeter;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoveMeterPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(LoveMeterPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theAnswerIsAlwaysTheSame() {
        assertEquals(LoveMeterPlugin.percent("Alex", "Steve"), LoveMeterPlugin.percent("steve", "ALEX"));
        player.performCommand("lovemeter Steve");
        int percent = LoveMeterPlugin.percent("Player", "Steve");
        assertEquals("§dPlayer + Steve: " + percent + "%", player.nextMessage());
        assertTrue(player.nextMessage().startsWith("§c") || percent < 5);
    }

    @Test
    void onlyNamesAreAllowed() {
        player.performCommand("lovemeter §4Steve");
        assertEquals("§cUse the names of players.", player.nextMessage());
    }
}
