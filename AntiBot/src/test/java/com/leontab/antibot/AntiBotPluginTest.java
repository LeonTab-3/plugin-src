package com.leontab.antibot;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

class AntiBotPluginTest {

    private ServerMock server;
    private AntiBotPlugin plugin;
    private PlayerMock player;
    private long now;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(AntiBotPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "antibot.manage", true);
        // The join of the player already counted with the real time
        now = System.currentTimeMillis() + 60_000;
        plugin.clock = new Clock() {
            @Override
            public ZoneId getZone() {
                return ZoneId.of("UTC");
            }
            @Override
            public Clock withZone(ZoneId zone) {
                return this;
            }
            @Override
            public Instant instant() {
                return Instant.ofEpochMilli(now);
            }
        };
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean attack(int accounts) {
        boolean allowed = true;
        for (int i = 0; i < accounts; i++) {
            allowed = plugin.mayJoin();
        }
        return allowed;
    }

    @Test
    void manyNewAccountsCloseTheDoor() {
        assertTrue(attack(6));
        assertFalse(plugin.mayJoin());
        now += 60_000;
        assertFalse(plugin.mayJoin());
        now += 61_000;
        assertTrue(plugin.mayJoin());
    }

    @Test
    void slowJoinsAreFine() {
        for (int i = 0; i < 50; i++) {
            now += 3000;
            assertTrue(plugin.mayJoin());
        }
    }

    @Test
    void theTeamCanOpenAgain() {
        attack(8);
        player.performCommand("antibot open");
        assertTrue(plugin.mayJoin());
    }
}
