package com.leontab.staffhours;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class StaffHoursPluginTest {

    private ServerMock server;
    private StaffHoursPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(StaffHoursPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "staffhours.see", true);
        player.addAttachment(plugin, "staffhours.member", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void weeksAreApart() {
        LocalDate monday = LocalDate.of(2027, 3, 1);
        for (int i = 0; i < 90; i++) {
            plugin.count(monday.plusDays(6));
        }
        plugin.count(monday.plusDays(7));
        plugin.show(player, "This week", monday.plusDays(7));
        plugin.show(player, "Last week", monday);
        assertEquals("§6This week:", player.nextMessage());
        assertEquals("§ePlayer: 1m", player.nextMessage());
        assertEquals("§6Last week:", player.nextMessage());
        assertEquals("§ePlayer: 1h 30m", player.nextMessage());
        plugin.count(monday.plusDays(14));
        plugin.show(player, "Old", monday);
        assertEquals("§6Old: nobody", player.nextMessage());
    }

    @Test
    void onlyTheTeamIsCounted() {
        PlayerMock guest = server.addPlayer("Guest");
        LocalDate sunday = LocalDate.of(2027, 3, 7);
        assertEquals(LocalDate.of(2027, 3, 1), StaffHoursPlugin.week(sunday));
        plugin.count(sunday);
        plugin.show(guest, "This week", LocalDate.of(2027, 3, 1));
        assertEquals("§6This week:", guest.nextMessage());
        assertEquals("§ePlayer: 1m", guest.nextMessage());
        assertNull(guest.nextMessage());
    }
}
