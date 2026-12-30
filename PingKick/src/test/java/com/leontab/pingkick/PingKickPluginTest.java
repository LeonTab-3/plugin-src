package com.leontab.pingkick;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PingKickPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private int ping;
    private PlayerMock slowPlayer;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        PingKickPlugin plugin = MockBukkit.load(PingKickPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "pingkick.bypass", true);
        slowPlayer = new PlayerMock(server, "Slow") {
            @Override
            public int getPing() {
                return ping;
            }
        };
        server.addPlayer(slowPlayer);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyLongProblemsCount() {
        ping = 900;
        server.getScheduler().performTicks(900);
        assertTrue(slowPlayer.nextMessage().contains("very slow"));
        ping = 50;
        server.getScheduler().performTicks(300);
        ping = 900;
        server.getScheduler().performTicks(900);
        assertTrue(slowPlayer.isOnline());
        server.getScheduler().performTicks(300);
        assertFalse(slowPlayer.isOnline());
        assertTrue(player.isOnline());
    }
}
