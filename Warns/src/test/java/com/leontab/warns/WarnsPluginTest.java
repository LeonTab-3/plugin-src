package com.leontab.warns;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.PlayerLoginEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;
import java.time.Clock;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class WarnsPluginTest {

    private ServerMock server;
    private WarnsPlugin plugin;
    private PlayerMock admin;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(WarnsPlugin.class);
        admin = server.addPlayer("Admin");
        admin.setOp(true);
        bob = server.addPlayer("Bob");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void warn(int times) {
        for (int i = 0; i < times; i++) {
            admin.performCommand("warn Bob Do not spam");
        }
    }

    private boolean canJoin() {
        PlayerLoginEvent event = new PlayerLoginEvent(bob, "localhost", InetAddress.getLoopbackAddress());
        server.getPluginManager().callEvent(event);
        return event.getResult() == PlayerLoginEvent.Result.ALLOWED;
    }

    @Test
    void thirdWarningKicks() {
        warn(2);
        assertTrue(bob.isOnline());
        warn(1);
        assertFalse(bob.isOnline());
        assertTrue(canJoin());
        assertEquals("Do not spam (Admin)", plugin.warningsOf(bob.getUniqueId()).get(0));
    }

    @Test
    void fifthWarningBansForADay() {
        warn(5);
        assertFalse(canJoin());
        plugin.clock = Clock.offset(Clock.systemUTC(), Duration.ofHours(25));
        assertTrue(canJoin());
    }

    @Test
    void takingAWarningBackEndsTheBan() {
        warn(5);
        admin.performCommand("unwarn Bob");
        assertEquals(4, plugin.warningsOf(bob.getUniqueId()).size());
        assertTrue(canJoin());
    }

    @Test
    void bansSurviveARestart() {
        warn(5);
        plugin.onEnable();
        assertFalse(canJoin());
    }

    @Test
    void normalPlayersCannotWarn() {
        bob.performCommand("warn Admin Haha");
        assertTrue(plugin.warningsOf(admin.getUniqueId()).isEmpty());
    }
}
