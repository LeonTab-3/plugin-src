package com.leontab.realtime;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

class RealTimePluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(RealTimePlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theDayBeginsAtSix() {
        assertEquals(0, RealTimePlugin.ticksOf(LocalTime.of(6, 0)));
        assertEquals(6000, RealTimePlugin.ticksOf(LocalTime.NOON));
        assertEquals(18_000, RealTimePlugin.ticksOf(LocalTime.MIDNIGHT));
        assertEquals(23_500, RealTimePlugin.ticksOf(LocalTime.of(5, 30)));
    }

    @Test
    void itIsOffAtFirst() {
        player.getWorld().setTime(1234);
        server.getScheduler().performTicks(200);
        assertNotEquals(RealTimePlugin.ticksOf(LocalTime.now(ZoneId.of("Europe/Berlin"))),
                player.getWorld().getTime() + 1);
    }
}
