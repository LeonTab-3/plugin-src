package com.leontab.tempban;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TempBanPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        TempBanPlugin plugin = MockBukkit.load(TempBanPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "tempban.use", true);
        player.addAttachment(plugin, "tempban.exempt", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void timesAreRead() {
        assertEquals(172_800_000, Times.parse("2d"));
        assertEquals(1_800_000, Times.parse("30m"));
        assertEquals(0, Times.parse("0d"));
        assertEquals(0, Times.parse("forever"));
        assertEquals("1d 12h", Times.format(Times.parse("36h")));
        assertEquals("1h 30m", Times.format(Times.parse("90m")));
    }

    @Test
    void wrongUseIsExplained() {
        PlayerMock other = server.addPlayer("Other");
        player.performCommand("tempban Other soon");
        assertTrue(player.nextMessage().startsWith("§cWrite the time"));
        player.performCommand("tempban Nobody 1d");
        assertEquals("§cA player called Nobody was never here.", player.nextMessage());
        player.performCommand("tempban Player 1d");
        assertEquals("§cPlayer cannot be banned.", player.nextMessage());
        assertTrue(other.isOnline());
    }
}
