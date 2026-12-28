package com.leontab.moblevels;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class MobLevelsPluginTest {

    private ServerMock server;
    private MobLevelsPlugin plugin;
    private World world;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MobLevelsPlugin.class);
        world = server.addSimpleWorld("world");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Location away(int blocks) {
        return world.getSpawnLocation().clone().add(blocks, 0, 0);
    }

    private LivingEntity spawn(EntityType type, int blocks, CreatureSpawnEvent.SpawnReason reason) {
        LivingEntity mob = (LivingEntity) world.spawnEntity(away(blocks), type);
        server.getPluginManager().callEvent(new CreatureSpawnEvent(mob, reason));
        return mob;
    }

    @Test
    void levelGrowsWithTheDistance() {
        assertEquals(1, plugin.levelAt(away(0)));
        assertEquals(1, plugin.levelAt(away(249)));
        assertEquals(2, plugin.levelAt(away(250)));
        assertEquals(5, plugin.levelAt(away(1000)));
        assertEquals(20, plugin.levelAt(away(1_000_000)));
    }

    @Test
    void monstersFarAwayAreStronger() {
        LivingEntity zombie = spawn(EntityType.ZOMBIE, 1000, CreatureSpawnEvent.SpawnReason.NATURAL);
        assertEquals(28, zombie.getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue(), 0.001);
        assertEquals(28, zombie.getHealth(), 0.001);
        assertTrue(zombie.getCustomName().contains("Lv. 5"));

        PlayerMock player = server.addPlayer();
        EntityDamageByEntityEvent hit = new EntityDamageByEntityEvent(zombie, player,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 10);
        server.getPluginManager().callEvent(hit);
        assertEquals(12, hit.getDamage(), 0.001);

        EntityDeathEvent death = new EntityDeathEvent(zombie, new ArrayList<>(), 5);
        server.getPluginManager().callEvent(death);
        assertEquals(9, death.getDroppedExp());
    }

    @Test
    void animalsAndBossesStayNormal() {
        assertEquals(1, plugin.levelOf(spawn(EntityType.COW, 1000, CreatureSpawnEvent.SpawnReason.NATURAL)));
        assertEquals(1, plugin.levelOf(spawn(EntityType.ZOMBIE, 1000, CreatureSpawnEvent.SpawnReason.CUSTOM)));
    }

    @Test
    void monstersAtTheSpawnStayNormal() {
        LivingEntity zombie = spawn(EntityType.ZOMBIE, 10, CreatureSpawnEvent.SpawnReason.NATURAL);
        assertEquals(20, zombie.getHealth(), 0.001);
        assertNull(zombie.getCustomName());
    }
}
