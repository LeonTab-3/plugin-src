package com.leontab.playertracker;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTrackerPluginTest {

    private ServerMock server;
    private PlayerTrackerPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(PlayerTrackerPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "playertracker.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Location at(double x, double z, float yaw) {
        return new Location(player.getWorld(), x, 5, z, yaw, 0);
    }

    @Test
    void theArrowDependsOnTheView() {
        // Yaw 0 looks towards bigger z
        assertEquals("↑", PlayerTrackerPlugin.arrowTo(at(0, 0, 0), at(0, 50, 0)));
        assertEquals("↓", PlayerTrackerPlugin.arrowTo(at(0, 0, 180), at(0, 50, 0)));
        assertEquals("→", PlayerTrackerPlugin.arrowTo(at(0, 0, 0), at(-50, 0, 0)));
        assertEquals("←", PlayerTrackerPlugin.arrowTo(at(0, 0, 0), at(50, 0, 0)));
    }

    @Test
    void sneakingHides() {
        player.setLocation(at(0, 0, 0));
        PlayerMock near = server.addPlayer();
        PlayerMock far = server.addPlayer();
        near.setLocation(at(10, 0, 0));
        far.setLocation(at(100, 0, 0));
        assertEquals(near, plugin.findClosest(player));
        near.setSneaking(true);
        assertEquals(far, plugin.findClosest(player));
        far.setLocation(at(2000, 0, 0));
        assertNull(plugin.findClosest(player));
    }
}
