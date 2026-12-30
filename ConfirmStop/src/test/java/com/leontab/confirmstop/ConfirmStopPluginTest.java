package com.leontab.confirmstop;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConfirmStopPluginTest {

    private ServerMock server;
    private ConfirmStopPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ConfirmStopPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theSecondTimeCounts() {
        assertFalse(plugin.mayRun("console", "stop", 1000));
        assertTrue(plugin.mayRun("console", "stop", 11_000));
        assertFalse(plugin.mayRun("console", "stop", 12_000));
        assertFalse(plugin.mayRun("console", "stop", 23_000));
        assertFalse(plugin.mayRun("somebody", "/minecraft:stop", 23_100));
    }

    @Test
    void theSameCommandIsNeeded() {
        assertFalse(plugin.mayRun("a", "/op Friend", 1000));
        assertFalse(plugin.mayRun("a", "/op Stranger", 2000));
        assertTrue(plugin.mayRun("a", "/op Stranger", 3000));
        assertTrue(plugin.mayRun("a", "/say stop", 3000));
    }
}
