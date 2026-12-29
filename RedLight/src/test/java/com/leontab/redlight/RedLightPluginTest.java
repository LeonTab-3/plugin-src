package com.leontab.redlight;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Horse;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RedLightPluginTest {

    private ServerMock server;
    private RedLightPlugin plugin;
    private PlayerMock player;
    private Location start;
    private Location finish;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(RedLightPlugin.class);
        server.getScheduler().performOneTick();
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "redlight.manage", true);
        start = new Location(player.getWorld(), 0, 5, 0);
        finish = new Location(player.getWorld(), 50, 5, 0);
        player.teleport(finish);
        player.performCommand("redlight setfinish");
        player.teleport(start);
        player.performCommand("redlight setstart");
        player.performCommand("redlight");
        player.performCommand("redlight start");
        assertTrue(plugin.isRunning());
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Location walkTo(double x) {
        Location to = new Location(player.getWorld(), x, 5, 0);
        PlayerMoveEvent event = new PlayerMoveEvent(player, to.clone().subtract(1, 0, 0), to);
        server.getPluginManager().callEvent(event);
        return event.getTo();
    }

    private void waitForRed() {
        while (plugin.isGreen()) {
            server.getScheduler().performOneTick();
        }
    }

    @Test
    void movingIsFineOnGreen() {
        assertEquals(20, walkTo(20).getX());
    }

    @Test
    void movingOnRedGoesBackAfterAMoment() {
        waitForRed();
        assertEquals(20, walkTo(20).getX());
        server.getScheduler().performTicks(20);
        assertEquals(start, walkTo(21));
        server.getScheduler().performTicks(45);
        assertTrue(plugin.isGreen());
        assertEquals(20, walkTo(20).getX());
    }

    @Test
    void theFirstAtTheFinishWins() {
        walkTo(49);
        assertFalse(plugin.isRunning());
        assertTrue(player.getInventory().contains(Material.DIAMOND, 3));
    }

    @Test
    void theRoundEndsAfterSomeTime() {
        server.getScheduler().performTicks(6000);
        assertFalse(plugin.isRunning());
        assertFalse(player.getInventory().contains(Material.DIAMOND));
    }

    @Test
    void nobodyRidesToTheFinish() {
        Horse horse = (Horse) player.getWorld().spawnEntity(start, EntityType.HORSE);
        VehicleEnterEvent event = new VehicleEnterEvent(horse, player);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
        player.performCommand("redlight stop");
        event = new VehicleEnterEvent(horse, player);
        server.getPluginManager().callEvent(event);
        assertFalse(event.isCancelled());
    }
}
