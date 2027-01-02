package com.leontab.trainstops;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.minecart.RideableMinecart;
import org.bukkit.event.vehicle.VehicleMoveEvent;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrainStopsPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Minecart cart;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(TrainStopsPlugin.class);
        player = server.addPlayer("Player");
        cart = player.getWorld().spawn(new Location(player.getWorld(), 0.5, 10, 0.5), RideableMinecart.class);
        player.getWorld().getBlockAt(1, 9, 0).setType(Material.GOLD_BLOCK);
        player.getWorld().getBlockAt(1, 10, 0).setType(Material.RAIL);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void drive() {
        cart.setVelocity(new Vector(0.4, 0, 0));
        server.getPluginManager().callEvent(new VehicleMoveEvent(cart, new Location(player.getWorld(), 0.9, 10, 0.5),
                new Location(player.getWorld(), 1.1, 10, 0.5)));
    }

    @Test
    void theTrainWaits() {
        drive();
        assertEquals(0, cart.getVelocity().length());
        server.getScheduler().performTicks(90);
        assertEquals(0, cart.getVelocity().length());
        server.getScheduler().performTicks(15);
        assertEquals(new Vector(0.4, 0, 0), cart.getVelocity());
    }

    @Test
    void otherRailsDoNothing() {
        player.getWorld().getBlockAt(1, 9, 0).setType(Material.STONE);
        drive();
        assertEquals(0.4, cart.getVelocity().length(), 0.001);
    }
}
