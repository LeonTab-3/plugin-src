package com.leontab.elitemobs;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EliteMobsPluginTest {

    private ServerMock server;
    private EliteMobsPlugin plugin;
    private PlayerMock player;
    private LivingEntity zombie;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(EliteMobsPlugin.class);
        player = server.addPlayer("Player");
        zombie = (LivingEntity) player.getWorld().spawnEntity(player.getLocation(), EntityType.ZOMBIE);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private double hit() {
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(zombie, player,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 4);
        server.getPluginManager().callEvent(event);
        return event.getDamage();
    }

    private void givePower(EliteMobsPlugin.Power power) {
        zombie.getPersistentDataContainer().set(new NamespacedKey(plugin, "power"), PersistentDataType.STRING,
                power.name());
    }

    @Test
    void powersAreDifferent() {
        assertEquals(4, hit());
        assertTrue(player.getFireTicks() <= 0);
        givePower(EliteMobsPlugin.Power.FIERY);
        hit();
        assertEquals(80, player.getFireTicks());
        givePower(EliteMobsPlugin.Power.GIANT);
        assertEquals(6, hit());
        givePower(EliteMobsPlugin.Power.FROZEN);
        hit();
        assertTrue(player.hasPotionEffect(PotionEffectType.SLOW));
    }

    @Test
    void normalMonstersHaveNoPower() {
        assertNull(plugin.powerOf(zombie));
    }
}
