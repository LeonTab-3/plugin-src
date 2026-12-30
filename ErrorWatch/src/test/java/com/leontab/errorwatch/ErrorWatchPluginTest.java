package com.leontab.errorwatch;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import com.destroystokyo.paper.exception.ServerInternalException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ErrorWatchPluginTest {

    private ServerMock server;
    private ErrorWatchPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ErrorWatchPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "errorwatch.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void errorsAreCounted() {
        player.performCommand("errorwatch");
        assertEquals("§aNo errors since the last start.", player.nextMessage());
        for (int i = 0; i < 3; i++) {
            server.getPluginManager().callEvent(new ServerExceptionEvent(new ServerInternalException("Oh no",
                    new IllegalStateException())));
        }
        String message = player.nextMessage();
        assertTrue(message.startsWith("§cNew error. Server: IllegalStateException in "), message);
        player.performCommand("errorwatch");
        assertEquals("§6The last errors, the newest at the end:", player.nextMessage());
        assertTrue(player.nextMessage().contains("(3x, "));
    }

    @Test
    void theListIsShort() {
        for (int i = 0; i < 30; i++) {
            plugin.add("Plugin" + i, new IllegalStateException());
            player.nextMessage();
        }
        player.performCommand("errorwatch");
        player.nextMessage();
        assertTrue(player.nextMessage().contains("Plugin10: "));
    }
}
