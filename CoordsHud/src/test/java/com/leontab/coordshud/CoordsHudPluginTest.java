package com.leontab.coordshud;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CoordsHudPluginTest {

    private CoordsHudPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        plugin = MockBukkit.load(CoordsHudPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "coordshud.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theCommandTurnsItOnAndOff() {
        assertFalse(plugin.isOn(player));
        player.performCommand("coords");
        assertTrue(plugin.isOn(player));
        player.performCommand("coords");
        assertFalse(plugin.isOn(player));
    }

    @Test
    void knowsTheDirection() {
        assertEquals("South", CoordsHudPlugin.directionOf(0));
        assertEquals("West", CoordsHudPlugin.directionOf(90));
        assertEquals("North", CoordsHudPlugin.directionOf(180));
        assertEquals("North", CoordsHudPlugin.directionOf(-180));
        assertEquals("East", CoordsHudPlugin.directionOf(-90));
        assertEquals("South", CoordsHudPlugin.directionOf(359));
    }

    @Test
    void knowsTheTime() {
        assertEquals("06:00", CoordsHudPlugin.clock(0));
        assertEquals("12:00", CoordsHudPlugin.clock(6000));
        assertEquals("00:00", CoordsHudPlugin.clock(18000));
        assertEquals("05:59", CoordsHudPlugin.clock(23999));
    }

    @Test
    void fillsInTheFormat() {
        Location location = new Location(player.getWorld(), -1.5, 64, 20.2, 90, 0);
        assertEquals("§6XYZ §f-2 64 20  §6West  §fPlains  §612:00", plugin.describe(location, 6000, "Plains"));
    }
}
