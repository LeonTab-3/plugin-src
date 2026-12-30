package com.leontab.autoreply;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AutoReplyPluginTest {

    private ServerMock server;
    private AutoReplyPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(AutoReplyPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void allWordsAreNeeded() {
        assertEquals("Use /spawn to get there.", plugin.findAnswer("Hey, WHERE is the spawn?"));
        assertNull(plugin.findAnswer("I am at spawn"));
        assertNull(plugin.findAnswer("where spawner"));
        assertNull(plugin.findAnswer("?"));
        assertNotNull(plugin.findAnswer("how how do i claim"));
    }

    @Test
    void answersNeedAPause() {
        assertTrue(plugin.isReady("a", 1000));
        assertFalse(plugin.isReady("a", 30_999));
        assertTrue(plugin.isReady("b", 30_999));
        assertTrue(plugin.isReady("a", 31_000));
    }
}
