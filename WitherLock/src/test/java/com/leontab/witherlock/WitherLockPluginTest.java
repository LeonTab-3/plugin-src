package com.leontab.witherlock;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WitherLockPluginTest {

    private ServerMock server;
    private WitherLockPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(WitherLockPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean spawns(CreatureSpawnEvent.SpawnReason reason) {
        Zombie zombie = player.getWorld().spawn(player.getLocation(), Zombie.class);
        CreatureSpawnEvent event = new CreatureSpawnEvent(zombie, reason);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void theSpawnIsSafe() {
        assertFalse(spawns(CreatureSpawnEvent.SpawnReason.BUILD_WITHER));
        assertEquals("§cBuild the wither in the Nether or deep under the ground.", player.nextMessage());
        assertTrue(spawns(CreatureSpawnEvent.SpawnReason.NATURAL));
    }

    @Test
    void someWorldsAreAllowed() {
        assertFalse(plugin.isAllowed(player.getLocation()));
        plugin.getConfig().set("worlds", List.of(player.getWorld().getName()));
        assertTrue(plugin.isAllowed(player.getLocation()));
        assertTrue(spawns(CreatureSpawnEvent.SpawnReason.BUILD_WITHER));
    }
}
