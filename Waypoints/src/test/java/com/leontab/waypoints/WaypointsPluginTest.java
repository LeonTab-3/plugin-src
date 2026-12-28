package com.leontab.waypoints;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WaypointsPluginTest {

    private ServerMock server;
    private WaypointsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(WaypointsPlugin.class);
        player = server.addPlayer("Player");
        // Looks to the south, which is +z
        player.setLocation(new Location(player.getWorld(), 0.5, 60, 0.5, 0, 0));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String lastMessage() {
        String last = null;
        for (String message = player.nextMessage(); message != null; message = player.nextMessage()) {
            last = message;
        }
        return last;
    }

    @Test
    void arrowsPointToTheGoal() {
        assertEquals('⬆', Compass.arrow(0, 10, 0)); // South, looking south
        assertEquals('➡', Compass.arrow(-10, 0, 0)); // West is on the right then
        assertEquals('⬅', Compass.arrow(10, 0, 0));
        assertEquals('⬇', Compass.arrow(0, -10, 0));
        assertEquals('⬆', Compass.arrow(0, -10, 180));
        assertEquals('⬆', Compass.arrow(0, -10, -180));
        assertEquals('⬈', Compass.arrow(-10, 10, 0));
        assertEquals('⬆', Compass.arrow(10, 0, -90));
        assertEquals('⬆', Compass.arrow(10, 0, 270));
    }

    @Test
    void theArrowLeadsToTheWaypoint() {
        player.performCommand("waypoint add home");
        player.setLocation(new Location(player.getWorld(), 0.5, 60, -99.5, 0, 0));
        player.performCommand("waypoint go home");
        server.getScheduler().performTicks(10);
        assertEquals("§6⬆ home (100 blocks)", lastMessage());
        player.setLocation(new Location(player.getWorld(), 0.5, 60, -1.5, 0, 0));
        server.getScheduler().performTicks(10);
        assertEquals("§aYou arrived at home.", lastMessage());
        server.getScheduler().performTicks(10);
        assertNull(lastMessage());
    }

    @Test
    void waypointsSurviveARestart() {
        player.performCommand("waypoint add home");
        plugin.onEnable();
        lastMessage();
        player.performCommand("waypoint");
        assertTrue(lastMessage().contains("home§7: x 0, y 60, z 0"));
    }

    @Test
    void deletedWaypointsAreGone() {
        player.performCommand("waypoint add home");
        player.performCommand("waypoint delete home");
        player.performCommand("waypoint go home");
        assertEquals("§cYou have no waypoint home.", lastMessage());
    }
}
