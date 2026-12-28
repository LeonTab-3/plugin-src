package com.leontab.spawn;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpawnPluginTest {

    private ServerMock server;
    private SpawnPlugin plugin;
    private PlayerMock player;
    private Location spawn;
    private Location away;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SpawnPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "spawn.set", true);
        spawn = new Location(player.getWorld(), 10.5, 60, -20.5, 90, 0);
        away = new Location(player.getWorld(), 1000, 60, 1000);
        player.setLocation(spawn);
        player.performCommand("setspawn");
        player.setLocation(away);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void playersComeBackAfterWaiting() {
        player.performCommand("spawn");
        server.getScheduler().performTicks(59);
        assertEquals(away, player.getLocation());
        server.getScheduler().performTicks(1);
        assertEquals(spawn, player.getLocation());
    }

    @Test
    void movingStopsTheTeleport() {
        player.performCommand("spawn");
        Location next = away.clone().add(1, 0, 0);
        player.simulatePlayerMove(next);
        server.getScheduler().performTicks(100);
        assertEquals(next, player.getLocation());
    }

    @Test
    void theSpawnSurvivesARestart() {
        plugin.onEnable();
        assertEquals(spawn, plugin.getSpawn());
    }

    @Test
    void playersRespawnThere() {
        player.setHealth(0);
        player.respawn();
        assertEquals(spawn, player.getLocation());
    }
}
