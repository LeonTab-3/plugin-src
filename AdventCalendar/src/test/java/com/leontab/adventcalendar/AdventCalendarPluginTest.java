package com.leontab.adventcalendar;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AdventCalendarPluginTest {

    private ServerMock server;
    private AdventCalendarPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(AdventCalendarPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Calendar on(int month, int day) {
        return new Calendar(plugin, player, LocalDate.of(2026, month, day));
    }

    @Test
    void oneDoorADay() {
        on(12, 6).click(player, 5, false);
        assertEquals("§aBehind the door: 2 diamond", player.nextMessage());
        on(12, 7).click(player, 5, false);
        assertNull(player.nextMessage());
        on(12, 7).click(player, 7, false);
        assertEquals("§cThis door stays closed until December 8.", player.nextMessage());
        on(12, 7).click(player, 0, false);
        assertEquals("§aBehind the door: 8 cookie", player.nextMessage());
    }

    @Test
    void inSummerAllDoorsStayClosed() {
        on(7, 24).click(player, 0, false);
        assertTrue(player.nextMessage().startsWith("§cThis door"));
    }
}
