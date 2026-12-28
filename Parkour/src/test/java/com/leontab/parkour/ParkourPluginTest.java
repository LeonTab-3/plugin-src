package com.leontab.parkour;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class ParkourPluginTest {

    private ServerMock server;
    private ParkourPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ParkourPlugin.class);
        player = server.addPlayer("Player");
        player.setOp(true);
        player.performCommand("parkour create test");
        player.setLocation(at(10));
        player.performCommand("parkour start test");
        player.setLocation(at(20));
        player.performCommand("parkour check test");
        player.setLocation(at(30));
        player.performCommand("parkour finish test");
        player.setLocation(at(0));
        setTime(0);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Location at(int x) {
        return new Location(player.getWorld(), x + 0.5, 60, 0.5);
    }

    private void setTime(long millis) {
        plugin.clock = Clock.fixed(Instant.ofEpochMilli(1_000_000 + millis), ZoneOffset.UTC);
    }

    private void walk(int... xs) {
        for (int x : xs) {
            player.simulatePlayerMove(at(x));
        }
    }

    private Long best() {
        return plugin.getCourse("test").bestMillis.get(player.getUniqueId());
    }

    @Test
    void bestTimeIsSaved() {
        walk(10);
        setTime(5000);
        walk(20, 30);
        assertEquals(5000, best());

        walk(10);
        setTime(15_000);
        walk(20, 30); // Slower than before
        assertEquals(5000, best());

        server.getPluginManager().disablePlugin(plugin);
        server.getPluginManager().enablePlugin(plugin);
        assertEquals(5000, best());
        assertTrue(plugin.getCourse("test").isReady());
    }

    @Test
    void checkpointsCannotBeSkipped() {
        walk(10, 30);
        assertNull(best());
        assertTrue(plugin.isRunning(player));
        walk(20, 30);
        assertNotNull(best());
    }

    @Test
    void checkpointCommandBringsThePlayerBack() {
        walk(10, 20, 25);
        player.performCommand("parkour checkpoint");
        assertEquals(20, player.getLocation().getBlockX());
        walk(30);
        assertNotNull(best());
    }

    @Test
    void teleportingEndsTheRun() {
        walk(10, 20);
        player.teleport(at(29));
        assertFalse(plugin.isRunning(player));
        walk(30);
        assertNull(best());
    }

    @Test
    void changingAParkourDeletesTheTimes() {
        walk(10, 20, 30);
        assertNotNull(best());
        player.performCommand("parkour check test");
        assertNull(best());
    }

    @Test
    void onlyOpsBuild() {
        player.setOp(false);
        player.performCommand("parkour delete test");
        assertNotNull(plugin.getCourse("test"));
    }

    @Test
    void timesAreReadable() {
        assertEquals("1:05.042", Course.format(65_042));
    }
}
