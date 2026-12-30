package com.leontab.poisondagger;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PoisonDaggerPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        PoisonDaggerPlugin plugin = MockBukkit.load(PoisonDaggerPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "poisondagger.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Location at(double z, float yaw) {
        return new Location(player.getWorld(), 0, 5, z, yaw, 0);
    }

    @Test
    void behindIsWhereTheVictimDoesNotLook() {
        // Yaw 0 looks towards bigger z
        assertTrue(PoisonDaggerPlugin.isBehind(at(0, 0), at(2, 0)));
        assertFalse(PoisonDaggerPlugin.isBehind(at(4, 180), at(2, 0)));
    }

    @Test
    void theHitPoisons() {
        PlayerMock victim = server.addPlayer();
        victim.setLocation(at(2, 0));
        player.setLocation(at(0, 0));
        player.performCommand("poisondagger");
        player.getInventory().setHeldItemSlot(0);
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(player, victim,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 4);
        server.getPluginManager().callEvent(event);
        assertEquals(8, event.getDamage());
        assertTrue(victim.hasPotionEffect(PotionEffectType.POISON));
    }
}
