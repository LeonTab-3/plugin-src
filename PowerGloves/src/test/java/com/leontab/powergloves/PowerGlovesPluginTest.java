package com.leontab.powergloves;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PowerGlovesPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        PowerGlovesPlugin plugin = MockBukkit.load(PowerGlovesPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "powergloves.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyWallsInFrontCount() {
        player.getWorld().getBlockAt(1, 10, 0).setType(Material.STONE);
        // -90 looks to the east
        assertTrue(PowerGlovesPlugin.isAtWall(new Location(player.getWorld(), 0.7, 10, 0.5, -90, 0)));
        assertFalse(PowerGlovesPlugin.isAtWall(new Location(player.getWorld(), 0.7, 10, 0.5, 90, 0)));
        assertFalse(PowerGlovesPlugin.isAtWall(new Location(player.getWorld(), 0.3, 10, 0.5, -90, 0)));
    }

    @Test
    void theGlovesLiftThePlayer() {
        player.getWorld().getBlockAt(1, 10, 0).setType(Material.STONE);
        player.setLocation(new Location(player.getWorld(), 0.7, 10, 0.5, -90, 0));
        server.getScheduler().performTicks(4);
        assertEquals(0, player.getVelocity().getY());
        player.performCommand("powergloves");
        player.getInventory().setItemInOffHand(player.getInventory().getItem(0));
        server.getScheduler().performTicks(4);
        assertEquals(0.25, player.getVelocity().getY(), 0.001);
    }
}
