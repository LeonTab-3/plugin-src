package com.leontab.commandcooldowns;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CommandCooldownsPluginTest {

    private ServerMock server;
    private CommandCooldownsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(CommandCooldownsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "commandcooldowns.bypass", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void playersHaveToWait() {
        UUID id = player.getUniqueId();
        assertEquals(0, plugin.use(id, "home", 1000));
        assertEquals(10, plugin.use(id, "home", 1000));
        assertEquals(1, plugin.use(id, "home", 10_500));
        assertEquals(0, plugin.use(id, "home", 11_000));
        assertEquals(0, plugin.use(id, "spawn", 11_000));
        assertEquals(0, plugin.use(id, "help", 11_000));
        assertEquals(0, plugin.use(id, "help", 11_000));
    }

    @Test
    void otherNamesAreKnown() {
        assertEquals("home", CommandCooldownsPlugin.realName("/essentials:HOME one"));
        assertEquals("home", CommandCooldownsPlugin.realName("/home"));
    }
}
