package com.leontab.playtime;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlaytimePluginTest {

    private ServerMock server;
    private PlaytimePlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(PlaytimePlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void play(int minutes) {
        for (int i = 0; i < minutes; i++) {
            Location location = player.getLocation();
            location.setYaw((location.getYaw() + 10) % 180);
            player.setLocation(location);
            server.getScheduler().performTicks(1200);
        }
    }

    @Test
    void everyHourGivesAReward() {
        play(59);
        assertEquals(59, plugin.minutesOf(player));
        assertFalse(player.getInventory().contains(Material.DIAMOND));
        play(1);
        assertTrue(player.getInventory().contains(Material.DIAMOND, 1));
        play(60);
        assertTrue(player.getInventory().contains(Material.DIAMOND, 2));
    }

    @Test
    void standingAroundDoesNotCount() {
        play(3);
        server.getScheduler().performTicks(1200 * 10);
        assertEquals(3, plugin.minutesOf(player));
    }

    @Test
    void timeSurvivesARestart() {
        play(7);
        server.getPluginManager().disablePlugin(plugin);
        server.getPluginManager().enablePlugin(plugin);
        assertEquals(7, plugin.minutesOf(player));
    }

    @Test
    void timeIsReadable() {
        assertEquals("5m", PlaytimePlugin.format(5));
        assertEquals("2h 5m", PlaytimePlugin.format(125));
    }
}
