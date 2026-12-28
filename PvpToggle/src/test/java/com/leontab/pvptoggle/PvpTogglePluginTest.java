package com.leontab.pvptoggle;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class PvpTogglePluginTest {

    private ServerMock server;
    private PvpTogglePlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(PvpTogglePlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean hit(PlayerMock attacker, PlayerMock victim) {
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(attacker, victim,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 2);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void bothHaveToWantTheFight() {
        assertTrue(hit(alice, bob));
        plugin.clock = Clock.offset(Clock.systemUTC(), Duration.ofSeconds(31));
        bob.performCommand("pvp");
        assertFalse(hit(alice, bob));
        assertFalse(hit(bob, alice));
        bob.performCommand("pvp");
        assertTrue(hit(alice, bob));
    }

    @Test
    void nobodyCanTurnItOffDuringAFight() {
        hit(alice, bob);
        bob.performCommand("pvp");
        assertTrue(plugin.hasPvp(bob));
        plugin.clock = Clock.offset(Clock.systemUTC(), Duration.ofSeconds(31));
        bob.performCommand("pvp");
        assertFalse(plugin.hasPvp(bob));
    }

    @Test
    void blockedHitsAreNotAFight() {
        bob.performCommand("pvp");
        hit(alice, bob);
        alice.performCommand("pvp");
        assertFalse(plugin.hasPvp(alice));
    }
}
