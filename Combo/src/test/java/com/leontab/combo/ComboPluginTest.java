package com.leontab.combo;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ComboPluginTest {

    private ServerMock server;
    private ComboPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ComboPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void rowsEnd() {
        UUID id = player.getUniqueId();
        assertEquals(1, plugin.count(id, 1000));
        assertEquals(2, plugin.count(id, 3000));
        assertEquals(3, plugin.count(id, 6000));
        assertEquals(1, plugin.count(id, 9001));
    }

    @Test
    void theDamageHasALimit() {
        assertEquals(1, plugin.factor(1), 0.001);
        assertEquals(1.1, plugin.factor(3), 0.001);
        assertEquals(1.3, plugin.factor(50), 0.001);
    }
}
