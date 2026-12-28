package com.leontab.trails;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrailsPluginTest {

    private ServerMock server;
    private TrailsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(TrailsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void choose(int slot) {
        player.performCommand("trail");
        assertTrue(player.simulateInventoryClick(slot).isCancelled());
        server.getScheduler().performOneTick();
    }

    @Test
    void trailsCanBeChosenAndTurnedOff() {
        assertNull(plugin.trailOf(player));
        choose(1);
        assertEquals(Trail.HEARTS, plugin.trailOf(player));
        choose(0);
        assertEquals(Trail.FLAMES, plugin.trailOf(player));
        choose(17);
        assertNull(plugin.trailOf(player));
        assertFalse(player.getInventory().contains(Material.BLAZE_POWDER));
    }

    @Test
    void emptySlotsDoNothing() {
        choose(2);
        choose(12);
        assertEquals(Trail.NOTES, plugin.trailOf(player));
    }

    @Test
    void walkingWithoutATrailWorks() {
        assertFalse(player.simulatePlayerMove(player.getLocation().clone().add(1, 0, 0)).isCancelled());
    }
}
