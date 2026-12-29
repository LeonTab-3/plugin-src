package com.leontab.countdown;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CountdownPluginTest {

    private ServerMock server;
    private CountdownPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(CountdownPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "countdown.manage", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void readsTimes() {
        assertEquals(90, CountdownPlugin.parse("90s"));
        assertEquals(600, CountdownPlugin.parse("10m"));
        assertEquals(5400, CountdownPlugin.parse("1h30M"));
        assertEquals(0, CountdownPlugin.parse(""));
        assertEquals(0, CountdownPlugin.parse("0s"));
        assertEquals(0, CountdownPlugin.parse("10"));
        assertEquals(0, CountdownPlugin.parse("25h"));
        assertEquals(0, CountdownPlugin.parse("-5m"));
        assertEquals("1:30", CountdownPlugin.format(90));
        assertEquals("1:01:05", CountdownPlugin.format(3665));
    }

    @Test
    void countsDownToZero() {
        player.performCommand("countdown 10s &bBig event");
        assertEquals("§6§bBig event§6: 0:10", player.nextMessage());
        server.getScheduler().performTicks(9 * 20);
        assertTrue(plugin.isRunning());
        assertNull(player.nextMessage());
        server.getScheduler().performTicks(20);
        assertFalse(plugin.isRunning());
        assertEquals("§6§bBig event§6: The time is up!", player.nextMessage());
    }

    @Test
    void canBeStopped() {
        player.performCommand("countdown 10s");
        player.performCommand("countdown stop");
        assertFalse(plugin.isRunning());
        server.getScheduler().performTicks(20 * 20);
        player.nextMessage();
        assertEquals("§eThe countdown was stopped.", player.nextMessage());
        assertNull(player.nextMessage());
    }

    @Test
    void onlyOneAtATime() {
        player.performCommand("countdown 10s");
        player.nextMessage();
        player.performCommand("countdown 20s");
        assertTrue(player.nextMessage().contains("already"));
    }
}
