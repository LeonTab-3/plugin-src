package com.leontab.elytrarace;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.event.player.PlayerMoveEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class ElytraRacePluginTest {

    private final Instant start = Instant.parse("2027-01-10T12:00:00Z");
    private ServerMock server;
    private ElytraRacePlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ElytraRacePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "elytrarace.manage", true);
        for (int x : new int[]{0, 50, 100}) {
            player.setLocation(at(x));
            player.performCommand("elytrarace addring");
        }
        player.setGliding(true);
        secondsLater(0);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Location at(double x) {
        return new Location(player.getWorld(), x, 100, 0);
    }

    private void secondsLater(long seconds) {
        plugin.clock = Clock.fixed(start.plusSeconds(seconds), ZoneOffset.UTC);
    }

    private void fly(double from, double to) {
        server.getPluginManager().callEvent(new PlayerMoveEvent(player, at(from), at(to)));
    }

    @Test
    void allRingsInTheRightOrder() {
        fly(-10, 10);
        fly(90, 110); // The second ring is missing
        assertNull(plugin.bestTimeOf(player));
        secondsLater(20);
        fly(40, 60);
        fly(90, 110);
        assertEquals(20_000, plugin.bestTimeOf(player));
        assertTrue(player.getInventory().contains(Material.DIAMOND));
    }

    @Test
    void onlyBetterTimesCount() {
        for (int seconds : new int[]{20, 30, 10}) {
            secondsLater(0);
            fly(-10, 10);
            secondsLater(seconds);
            fly(40, 60);
            fly(90, 110);
        }
        assertEquals(10_000, plugin.bestTimeOf(player));
    }

    @Test
    void landingEndsTheRace() {
        fly(-10, 10);
        player.setGliding(false);
        fly(10, 11);
        player.setGliding(true);
        fly(40, 60);
        fly(90, 110);
        assertNull(plugin.bestTimeOf(player));
    }

    @Test
    void ringsAndTimesSurviveARestart() {
        fly(-10, 10);
        secondsLater(20);
        fly(40, 60);
        fly(90, 110);
        plugin.onEnable();
        assertEquals(20_000, plugin.bestTimeOf(player));
    }

    @Test
    void fastPlayersHitTheRingToo() {
        Ring ring = Ring.parse("world;0.0;100.0;0.0;90.0");
        World world = server.addSimpleWorld("world");
        assertEquals(ring, Ring.parse(ring.toString()));
        assertTrue(ring.isPassed(new Location(world, -50, 100, 0), new Location(world, 50, 100, 0), 4));
        assertFalse(ring.isPassed(new Location(world, -50, 105, 0), new Location(world, 50, 105, 0), 4));
        assertFalse(ring.isPassed(new Location(world, 5, 100, 0), new Location(world, 50, 100, 0), 4));
    }
}
