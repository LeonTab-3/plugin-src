package com.leontab.seen;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SeenPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        SeenPlugin plugin = MockBukkit.load(SeenPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "seen.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void playersAreRemembered() {
        PlayerMock bob = server.addPlayer("Bob");
        player.performCommand("seen bob");
        assertEquals("§eBob is online.", player.nextMessage());
        player.nextMessage();
        bob.disconnect();
        player.performCommand("seen BOB");
        assertTrue(player.nextMessage().startsWith("§eBob was here "));
        player.nextMessage();
        player.performCommand("seen Nobody");
        assertEquals("§cNobody was never here.", player.nextMessage());
    }

    @Test
    void wrongNamesShowTheHelp() {
        assertFalse(player.performCommand("seen ../config"));
        assertFalse(player.performCommand("seen"));
        player.nextMessage();
        player.nextMessage();
        player.performCommand("seen Player");
        assertEquals("§ePlayer is online.", player.nextMessage());
        assertTrue(player.nextMessage().startsWith("§7First visit: "));
    }
}
