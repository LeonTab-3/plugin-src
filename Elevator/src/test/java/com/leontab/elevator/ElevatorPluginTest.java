package com.leontab.elevator;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ElevatorPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private World world;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ElevatorPlugin.class);
        player = server.addPlayer("Player");
        world = player.getWorld();
        world.getBlockAt(0, 50, 0).setType(Material.LAPIS_BLOCK);
        world.getBlockAt(0, 60, 0).setType(Material.LAPIS_BLOCK);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void standAt(double y) {
        player.setLocation(new Location(world, 0.5, y, 0.5));
    }

    @Test
    void jumpingGoesUp() {
        standAt(51);
        player.simulatePlayerMove(new Location(world, 0.5, 51.42, 0.5));
        server.getScheduler().performOneTick();
        assertEquals(61, player.getLocation().getY());
    }

    @Test
    void sneakingGoesDown() {
        standAt(61);
        player.simulateSneak(true);
        server.getScheduler().performOneTick();
        assertEquals(51, player.getLocation().getY());
    }

    @Test
    void blockedFloorIsSkipped() {
        world.getBlockAt(0, 61, 0).setType(Material.STONE);
        standAt(51);
        player.simulatePlayerMove(new Location(world, 0.5, 51.42, 0.5));
        server.getScheduler().performOneTick();
        assertEquals(51.42, player.getLocation().getY(), 0.001);
    }

    @Test
    void otherBlocksDoNothing() {
        world.getBlockAt(0, 50, 0).setType(Material.STONE);
        standAt(51);
        player.simulatePlayerMove(new Location(world, 0.5, 51.42, 0.5));
        server.getScheduler().performOneTick();
        assertEquals(51.42, player.getLocation().getY(), 0.001);
    }
}
