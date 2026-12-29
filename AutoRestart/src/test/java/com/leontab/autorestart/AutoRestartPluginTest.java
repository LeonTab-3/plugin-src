package com.leontab.autorestart;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class AutoRestartPluginTest {

    private AutoRestartPlugin plugin;
    private PlayerMock admin;
    private final Instant start = Instant.parse("2027-01-10T12:00:00Z");
    private int restarts;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        plugin = MockBukkit.load(AutoRestartPlugin.class);
        plugin.getConfig().set("time-zone", "UTC");
        plugin.clock = Clock.fixed(start, ZoneOffset.UTC);
        plugin.onEnable();
        plugin.restart = () -> restarts++;
        admin = server.addPlayer("Admin");
        admin.addAttachment(plugin, "autorestart.manage", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void secondsLater(long seconds) {
        plugin.clock = Clock.fixed(start.plusSeconds(seconds), ZoneOffset.UTC);
        plugin.everySecond();
    }

    @Test
    void findsTheNextTime() {
        assertEquals(Instant.parse("2027-01-11T04:00:00Z"), plugin.nextAfter(start));
        assertEquals(Instant.parse("2027-01-12T04:00:00Z"), plugin.nextAfter(Instant.parse("2027-01-11T04:00:00Z")));
        assertEquals(Instant.parse("2027-01-11T04:00:00Z"), plugin.nextAfter(Instant.parse("2027-01-11T03:59:59Z")));
    }

    @Test
    void warnsAndRestartsOnce() {
        secondsLater(16 * 3600 - 602);
        while (admin.nextMessage() != null) {
            // Only removes the earlier warnings
        }
        secondsLater(16 * 3600 - 599); // The server was slow and skipped the exact second
        assertEquals("§eThe server restarts in 10 minutes.", admin.nextMessage());
        secondsLater(16 * 3600 - 598);
        assertNull(admin.nextMessage());
        secondsLater(16 * 3600);
        secondsLater(16 * 3600 + 1);
        assertEquals(1, restarts);
    }

    @Test
    void theAdminCanRestartEarlier() {
        admin.performCommand("autorestart 2");
        secondsLater(119);
        assertEquals(0, restarts);
        secondsLater(120);
        assertEquals(1, restarts);
    }

    @Test
    void cancellingLeavesOutOne() {
        admin.performCommand("autorestart cancel");
        secondsLater(16 * 3600 + 5);
        assertEquals(0, restarts);
        secondsLater(40 * 3600);
        assertEquals(1, restarts);
    }

    @Test
    void cancellingAManualOneKeepsTheDailyOne() {
        admin.performCommand("autorestart 2");
        admin.performCommand("autorestart cancel");
        secondsLater(120);
        assertEquals(0, restarts);
        secondsLater(16 * 3600);
        assertEquals(1, restarts);
    }
}
