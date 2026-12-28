package com.leontab.happyhour;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class HappyHourPluginTest {

    private ServerMock server;
    private HappyHourPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(HappyHourPlugin.class);
        setTime("12:00");
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void setTime(String time) {
        plugin.clock = Clock.fixed(Instant.parse("2026-05-10T" + time + ":00Z"), ZoneOffset.UTC);
    }

    private int collect(int amount) {
        PlayerExpChangeEvent event = new PlayerExpChangeEvent(player, amount);
        server.getPluginManager().callEvent(event);
        return event.getAmount();
    }

    @Test
    void experienceIsDoubledAtTheRightTime() {
        setTime("17:59");
        assertEquals(7, collect(7));
        setTime("18:00");
        assertEquals(14, collect(7));
        setTime("18:59");
        assertEquals(14, collect(7));
        setTime("19:00");
        assertEquals(7, collect(7));
    }

    @Test
    void opsCanStartOne() {
        player.performCommand("happyhour start");
        assertFalse(plugin.isHappyHour());
        player.setOp(true);
        player.performCommand("happyhour start");
        assertTrue(plugin.isHappyHour());
        setTime("13:01");
        assertFalse(plugin.isHappyHour());
    }

    @Test
    void lostExperienceIsNotDoubled() {
        setTime("18:30");
        assertEquals(-5, collect(-5));
    }
}
