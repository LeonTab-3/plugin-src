package com.leontab.lightsout;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class LightsOutPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Lamps lamps;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(LightsOutPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("lightsout");
        lamps = (Lamps) player.getOpenInventory().getTopInventory().getHolder();
        Arrays.fill(lamps.on, false);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void aCornerHasThreeLamps() {
        lamps.press(0);
        int count = 0;
        for (boolean lamp : lamps.on) {
            count += lamp ? 1 : 0;
        }
        assertEquals(3, count);
        assertTrue(lamps.on[1]);
        assertTrue(lamps.on[5]);
    }

    @Test
    void theLastLampWins() {
        lamps.press(12);
        assertFalse(lamps.isDark());
        lamps.click(player, 22, false);
        assertTrue(lamps.isDark());
        assertEquals("§aIt is dark! You needed 1 moves.", player.nextMessage());
    }
}
