package org.example.rtpgui;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RTPGUIPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Location start;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(RTPGUIPlugin.class);
        player = server.addPlayer("Player");
        start = player.getLocation();
        player.performCommand("rtp");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private double distance() {
        return player.getLocation().distance(start);
    }

    @Test
    void theClickStartsACountdown() {
        player.simulateInventoryClick(13);
        server.getScheduler().performTicks(50);
        assertEquals(0, distance());
        server.getScheduler().performTicks(20);
        assertTrue(distance() > 1);
        Location place = player.getLocation();
        assertTrue(place.getBlock().getType().isAir());
        assertTrue(place.clone().subtract(0, 1, 0).getBlock().getType().isSolid());

        // The next one has to wait
        player.performCommand("rtp");
        player.simulateInventoryClick(13);
        server.getScheduler().performTicks(100);
        assertEquals(place, player.getLocation());
    }

    @Test
    void movingStopsIt() {
        player.simulateInventoryClick(13);
        server.getScheduler().performTicks(25);
        player.simulatePlayerMove(start.clone().add(1, 0, 0));
        server.getScheduler().performTicks(100);
        assertEquals(1, distance());
    }

    @Test
    void theOtherItemsDoNothing() {
        assertTrue(player.simulateInventoryClick(0).isCancelled());
        assertEquals(Material.BLACK_STAINED_GLASS_PANE,
                player.getOpenInventory().getTopInventory().getItem(0).getType());
        server.getScheduler().performTicks(100);
        assertEquals(0, distance());
    }
}
