package com.leontab.newbieprotection;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import be.seeseemelk.mockbukkit.entity.TNTPrimedMock;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class NewbieProtectionPluginTest {

    private ServerMock server;
    private NewbieProtectionPlugin plugin;
    private PlayerMock newbie;
    private PlayerMock veteran;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(NewbieProtectionPlugin.class);
        newbie = server.addPlayer("Newbie");
        veteran = server.addPlayer("Veteran");
        plugin.startProtection(newbie);
        plugin.protect(veteran, 0);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean canHurt(Entity attacker, PlayerMock victim) {
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(attacker, victim,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void protectionWorksInBothDirections() {
        assertFalse(canHurt(veteran, newbie));
        assertFalse(canHurt(newbie, veteran));
    }

    @Test
    void protectionEndsAfterTheTime() {
        server.getScheduler().performTicks(20 * (30 * 60 - 1));
        assertFalse(canHurt(veteran, newbie));
        server.getScheduler().performTicks(20);
        assertTrue(canHurt(veteran, newbie));
        assertEquals(0, plugin.secondsLeft(newbie));
    }

    @Test
    void playersCanEndItThemselves() {
        newbie.performCommand("protection");
        assertFalse(canHurt(veteran, newbie));
        newbie.performCommand("protection end");
        assertTrue(canHurt(veteran, newbie));
        assertTrue(canHurt(newbie, veteran));
    }

    @Test
    void explosionsAndCloudsOfPlayersDoNotHurtEither() {
        // MockBukkit cannot spawn TNT yet
        TNTPrimed tnt = new TNTPrimedMock(server, UUID.randomUUID()) {
        };
        assertTrue(canHurt(tnt, newbie));
        tnt.setSource(veteran);
        assertFalse(canHurt(tnt, newbie));
        AreaEffectCloud cloud = (AreaEffectCloud) newbie.getWorld()
                .spawnEntity(newbie.getLocation(), EntityType.AREA_EFFECT_CLOUD);
        assertTrue(canHurt(cloud, newbie));
        cloud.setSource(veteran);
        assertFalse(canHurt(cloud, newbie));
    }
}
