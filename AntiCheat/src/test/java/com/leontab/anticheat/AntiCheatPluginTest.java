package com.leontab.anticheat;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AntiCheatPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        AntiCheatPlugin plugin = MockBukkit.load(AntiCheatPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "anticheat.alerts", true);
        player.setAllowFlight(false);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Location walk(double x, double y) {
        Location from = player.getLocation();
        Location to = from.clone().add(x, y, 0);
        PlayerMoveEvent event = new PlayerMoveEvent(player, from, to);
        server.getPluginManager().callEvent(event);
        player.setLocation(event.getTo());
        return event.getTo();
    }

    private String alerts() {
        while (player.nextMessage() != null) {
            // Only the answer to the command counts
        }
        player.performCommand("anticheat Player");
        return player.nextMessage();
    }

    @Test
    void walkingAndFallingAreFine() {
        player.setLocation(new Location(player.getWorld(), 0, 5, 0));
        for (int i = 0; i < 60; i++) {
            walk(0.28, 0);
        }
        player.getWorld().getBlockAt(0, 104, 0).setType(Material.STONE);
        player.setLocation(new Location(player.getWorld(), 0, 105, 0));
        for (int i = 0; i < 90; i++) {
            walk(0.28, i < 3 ? 0 : -1);
        }
        assertEquals("§ePlayer in the last five minutes: nothing", alerts());
    }

    @Test
    void whoStaysInTheAirGoesBack() {
        player.setLocation(new Location(player.getWorld(), 0, 5, 0));
        walk(0.1, 0);
        for (int i = 0; i < 27; i++) {
            walk(0.1, 0.3);
        }
        assertEquals(5, player.getLocation().getY());
        assertTrue(alerts().endsWith("fly: 1"));
    }

    @Test
    void runningTooFastIsNoticed() {
        player.setLocation(new Location(player.getWorld(), 0, 5, 0));
        for (int i = 0; i < 20; i++) {
            walk(0.9, 0);
        }
        assertTrue(alerts().endsWith("speed: 1"));
    }

    @Test
    void theDistanceGoesToTheSideOfTheEnemy() {
        BoundingBox enemy = new BoundingBox(3, 0, -0.3, 3.6, 1.8, 0.3);
        assertEquals(3, AntiCheatPlugin.distance(new Vector(0, 1.6, 0), enemy), 0.001);
        assertEquals(0, AntiCheatPlugin.distance(new Vector(3.2, 1, 0), enemy), 0.001);
        assertEquals(5, AntiCheatPlugin.distance(new Vector(0, 5.8, 0), enemy), 0.001);
    }
}
