package com.leontab.meteor;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MeteorPluginTest {

    private ServerMock server;
    private MeteorPlugin plugin;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MeteorPlugin.class);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @RepeatedTest(20)
    void meteorsLandNearAPlayer() {
        PlayerMock player = server.addPlayer("Player");
        Location start = player.getLocation();
        Location meteor = plugin.fall();
        double distance = Math.hypot(meteor.getX() - start.getX(), meteor.getZ() - start.getZ());
        assertTrue(distance > 38 && distance < 102, "Distance: " + distance);
        assertTrue(plugin.getConfig().contains("blocks." + meteor.getBlock().getType().name()));
        // It lies on the ground
        Block ground = meteor.getBlock().getRelative(0, -2, 0);
        assertFalse(ground.getType().isAir());
        assertFalse(plugin.getConfig().contains("blocks." + ground.getType().name()));
    }

    @Test
    void nothingHappensWithoutPlayers() {
        assertNull(plugin.fall());
    }

    @Test
    void onlyOpsCanCallOne() {
        PlayerMock player = server.addPlayer("Player");
        player.nextMessage();
        assertFalse(player.hasPermission("meteor.start"));
        player.addAttachment(plugin, "meteor.start", true);
        player.performCommand("meteor");
        assertTrue(player.nextMessage().contains("A meteor landed"));
    }
}
