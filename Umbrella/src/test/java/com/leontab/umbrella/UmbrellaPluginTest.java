package com.leontab.umbrella;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UmbrellaPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        UmbrellaPlugin plugin = MockBukkit.load(UmbrellaPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "umbrella.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void whoHoldsItFloats() {
        server.getScheduler().performTicks(10);
        assertFalse(player.hasPotionEffect(PotionEffectType.SLOW_FALLING));
        player.performCommand("umbrella");
        server.getScheduler().performTicks(10);
        assertTrue(player.hasPotionEffect(PotionEffectType.SLOW_FALLING));
    }

    @Test
    void lightningIsNoProblem() {
        player.performCommand("umbrella");
        EntityDamageEvent event = new EntityDamageEvent(player, EntityDamageEvent.DamageCause.LIGHTNING, 5);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
        event = new EntityDamageEvent(player, EntityDamageEvent.DamageCause.FALL, 5);
        server.getPluginManager().callEvent(event);
        assertFalse(event.isCancelled());
    }
}
