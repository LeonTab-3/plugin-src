package com.leontab.back;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BackPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Location first;
    private Location second;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        BackPlugin plugin = MockBukkit.load(BackPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "back.use", true);
        first = new Location(player.getWorld(), 0, 70, 0);
        second = new Location(player.getWorld(), 100, 70, 0);
        player.setLocation(first);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void teleportEvent(Location from, Location to) {
        server.getPluginManager().callEvent(new PlayerTeleportEvent(player, from, to,
                PlayerTeleportEvent.TeleportCause.PLUGIN));
        player.setLocation(to);
    }

    @Test
    void goesBackAfterATeleport() {
        teleportEvent(first, second);
        player.performCommand("back");
        assertEquals(second, player.getLocation());
        server.getScheduler().performTicks(60);
        assertEquals(first, player.getLocation());
    }

    @Test
    void shortTeleportsDoNotCount() {
        teleportEvent(first, second);
        teleportEvent(second, second.clone().add(3, 0, 0));
        player.performCommand("back");
        server.getScheduler().performTicks(60);
        assertEquals(first, player.getLocation());
    }

    @Test
    void movingStopsIt() {
        teleportEvent(first, second);
        player.performCommand("back");
        server.getPluginManager().callEvent(new PlayerMoveEvent(player, second, second.clone().add(1, 0, 0)));
        server.getScheduler().performTicks(60);
        assertEquals(second, player.getLocation());
    }

    @Test
    void withoutAPlaceNothingHappens() {
        player.performCommand("back");
        assertEquals("§cThere is no place to go back to.", player.nextMessage());
    }
}
