package com.leontab.jointitles;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JoinTitlesPluginTest {

    private ServerMock server;
    private JoinTitlesPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(JoinTitlesPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void namesAreFilledIn() {
        assertEquals("§ePlayer, 1 of " + server.getMaxPlayers() + " players are here", plugin.text(player, "subtitle"));
    }

    @Test
    void theTitleComesAfterTheJoin() {
        PlayerMock friend = server.addPlayer("Friend");
        assertNull(friend.nextTitle());
        server.getScheduler().performTicks(30);
        assertNotNull(friend.nextTitle());
    }
}
