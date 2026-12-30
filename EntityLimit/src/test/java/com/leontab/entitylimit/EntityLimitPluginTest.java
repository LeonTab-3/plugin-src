package com.leontab.entitylimit;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EntityLimitPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(EntityLimitPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean canSpawn(EntityType type, CreatureSpawnEvent.SpawnReason reason) {
        Location place = new Location(player.getWorld(), 5, 5, 5);
        CreatureSpawnEvent event = new CreatureSpawnEvent((LivingEntity) player.getWorld().spawnEntity(place, type),
                reason);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void everyKindHasItsOwnLimit() {
        for (int i = 0; i < 40; i++) {
            assertTrue(canSpawn(EntityType.COW, CreatureSpawnEvent.SpawnReason.BREEDING));
        }
        assertFalse(canSpawn(EntityType.COW, CreatureSpawnEvent.SpawnReason.BREEDING));
        assertTrue(canSpawn(EntityType.COW, CreatureSpawnEvent.SpawnReason.CUSTOM));
        assertTrue(canSpawn(EntityType.ZOMBIE, CreatureSpawnEvent.SpawnReason.NATURAL));
    }
}
