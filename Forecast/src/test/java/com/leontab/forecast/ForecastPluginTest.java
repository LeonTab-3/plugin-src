package com.leontab.forecast;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ForecastPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ForecastPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theSunIsPredicted() {
        assertEquals("The night begins in about 10 minutes.", ForecastPlugin.sun(1000));
        assertEquals("The night begins in about 11 minutes.", ForecastPlugin.sun(23900));
        assertEquals("The sun rises in about a minute.", ForecastPlugin.sun(22500));
    }

    @Test
    void theMoonChangesEveryDay() {
        assertEquals("full moon", ForecastPlugin.moon(5000));
        assertEquals("new moon", ForecastPlugin.moon(4 * 24000 + 100));
        assertEquals("full moon", ForecastPlugin.moon(8 * 24000));
    }

    @Test
    void timesAreRounded() {
        assertEquals("about a minute", ForecastPlugin.minutes(0));
        assertEquals("about 5 minutes", ForecastPlugin.minutes(6100));
    }
}
