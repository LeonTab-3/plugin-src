package com.leontab.eventcalendar;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class EventCalendarPluginTest {

    private ServerMock server;
    private EventCalendarPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(EventCalendarPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "eventcalendar.manage", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void eventsAreSorted() {
        player.performCommand("events add 24.12.2098 18:30 Second party");
        player.performCommand("events add 01.02.2097 10:00 First party");
        assertEquals("§aThe event is in the calendar.", player.nextMessage());
        player.nextMessage();
        player.performCommand("events");
        player.nextMessage();
        assertEquals("§e1. 01.02.2097 10:00 First party", player.nextMessage());
        player.performCommand("events add 31.02.2097 10:00 Never");
        assertEquals("§e2. 24.12.2098 18:30 Second party", player.nextMessage());
        assertEquals("§cWrite the time like 24.12.2027 18:30.", player.nextMessage());
    }

    @Test
    void everybodyIsReminded() {
        player.performCommand("events add 24.12.2098 18:30 Party");
        player.nextMessage();
        LocalDateTime start = LocalDateTime.of(2098, 12, 24, 18, 30);
        plugin.pass(start.minusMinutes(70));
        assertNull(player.nextMessage());
        plugin.pass(start.minusMinutes(58));
        assertEquals("§6Party§e starts in 60 minutes.", player.nextMessage());
        plugin.pass(start.minusMinutes(2));
        assertEquals("§6Party§e starts in 10 minutes.", player.nextMessage());
        plugin.pass(start);
        assertEquals("§6Party§e starts in 1 minute.", player.nextMessage());
        assertEquals("§6§lParty starts now!", player.nextMessage());
        player.performCommand("events");
        assertEquals("§6No events are planned.", player.nextMessage());
    }
}
