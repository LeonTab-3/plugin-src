package com.leontab.scarecrow;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScarecrowPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private ArmorStand stand;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ScarecrowPlugin.class);
        player = server.addPlayer("Player");
        stand = player.getWorld().spawn(player.getLocation(), ArmorStand.class);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void thePumpkinMatters() {
        assertFalse(ScarecrowPlugin.isScarecrow(stand));
        stand.getEquipment().setHelmet(new ItemStack(Material.IRON_HELMET));
        assertFalse(ScarecrowPlugin.isScarecrow(stand));
        stand.getEquipment().setHelmet(new ItemStack(Material.CARVED_PUMPKIN));
        assertTrue(ScarecrowPlugin.isScarecrow(stand));
        assertFalse(ScarecrowPlugin.isScarecrow(player));
    }

    @Test
    void monstersStayAway() {
        stand.getEquipment().setHelmet(new ItemStack(Material.JACK_O_LANTERN));
        assertTrue(isCancelled(EntityType.ZOMBIE, 10, CreatureSpawnEvent.SpawnReason.NATURAL));
        assertFalse(isCancelled(EntityType.ZOMBIE, 40, CreatureSpawnEvent.SpawnReason.NATURAL));
        assertFalse(isCancelled(EntityType.ZOMBIE, 10, CreatureSpawnEvent.SpawnReason.SPAWNER));
        assertFalse(isCancelled(EntityType.COW, 10, CreatureSpawnEvent.SpawnReason.NATURAL));
    }

    private boolean isCancelled(EntityType type, int distance, CreatureSpawnEvent.SpawnReason reason) {
        LivingEntity mob = (LivingEntity) player.getWorld().spawnEntity(stand.getLocation().add(distance, 0, 0), type);
        CreatureSpawnEvent event = new CreatureSpawnEvent(mob, reason);
        server.getPluginManager().callEvent(event);
        return event.isCancelled();
    }
}
