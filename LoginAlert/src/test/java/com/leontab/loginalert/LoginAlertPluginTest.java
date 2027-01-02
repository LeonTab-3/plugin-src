package com.leontab.loginalert;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.jupiter.api.Assertions.*;

class LoginAlertPluginTest {

    private ServerMock server;
    private LoginAlertPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LoginAlertPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String join(int lastNumber) throws UnknownHostException {
        while (player.nextMessage() != null) {
            // Only new messages count
        }
        plugin.remember(player, InetAddress.getByAddress(new byte[]{10, 0, 0, (byte) lastNumber}));
        return player.nextMessage();
    }

    @Test
    void newConnectionsAreReported() throws UnknownHostException {
        join(1);
        assertNull(join(1));
        assertNotNull(join(2));
        assertNull(join(1));
    }

    @Test
    void onlyTheLastVisitsAreShown() throws UnknownHostException {
        for (int i = 0; i < 15; i++) {
            join(1);
        }
        player.performCommand("logins");
        assertEquals("§6Your last visits:", player.nextMessage());
        for (int i = 0; i < 10; i++) {
            assertTrue(player.nextMessage().startsWith("§f20"));
        }
        assertNull(player.nextMessage());
    }
}
