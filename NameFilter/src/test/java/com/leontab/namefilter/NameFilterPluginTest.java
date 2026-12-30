package com.leontab.namefilter;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NameFilterPluginTest {

    private ServerMock server;
    private NameFilterPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(NameFilterPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void hiddenWordsAreFound() {
        assertTrue(plugin.isForbidden("TheAdmin"));
        assertTrue(plugin.isForbidden("x_4dm1n_x"));
        assertTrue(plugin.isForbidden("0wn3r"));
        assertFalse(plugin.isForbidden("Steve"));
        assertFalse(plugin.isForbidden("Adam1"));
    }
}
