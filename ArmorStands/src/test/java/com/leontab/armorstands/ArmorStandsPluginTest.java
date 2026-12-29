package com.leontab.armorstands;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ArmorStandsPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private ArmorStand stand;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        ArmorStandsPlugin plugin = MockBukkit.load(ArmorStandsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "armorstands.use", true);
        stand = (ArmorStand) player.getWorld().spawnEntity(player.getLocation(), EntityType.ARMOR_STAND);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    /** Returns whether the hit was used for a change, so that it does no damage. */
    private boolean hit() {
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(player, stand,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1);
        server.getPluginManager().callEvent(event);
        return event.isCancelled();
    }

    @Test
    void oneCommandIsForOneHit() {
        assertFalse(stand.hasArms());
        player.performCommand("armorstand arms");
        assertTrue(hit());
        assertTrue(stand.hasArms());
        assertFalse(hit());
        assertTrue(stand.hasArms());
    }

    @Test
    void theSameCommandTurnsItOffAgain() {
        player.performCommand("armorstand small");
        hit();
        assertTrue(stand.isSmall());
        player.performCommand("armorstand SMALL");
        hit();
        assertFalse(stand.isSmall());
    }

    @Test
    void namesCanHaveSpacesAndColors() {
        player.performCommand("armorstand name &6Sir Lancelot");
        hit();
        assertEquals("§6Sir Lancelot", stand.getCustomName());
        assertTrue(stand.isCustomNameVisible());
        player.performCommand("armorstand reset");
        hit();
        assertNull(stand.getCustomName());
    }

    @Test
    void posesNeedArms() {
        player.performCommand("armorstand wave");
        hit();
        assertTrue(stand.hasArms());
        assertEquals(Math.toRadians(-160), stand.getRightArmPose().getX(), 0.001);
    }

    @Test
    void unknownChangesDoNothing() {
        player.performCommand("armorstand explode");
        player.performCommand("armorstand name");
        assertFalse(hit());
    }
}
