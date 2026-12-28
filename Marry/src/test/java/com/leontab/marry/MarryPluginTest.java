package com.leontab.marry;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class MarryPluginTest {

    private ServerMock server;
    private MarryPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MarryPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void marry() {
        alice.performCommand("marry Bob");
        bob.performCommand("marry Alice");
    }

    private boolean canHit(PlayerMock attacker, PlayerMock victim) {
        EntityDamageByEntityEvent hit = new EntityDamageByEntityEvent(attacker, victim,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 4);
        server.getPluginManager().callEvent(hit);
        return !hit.isCancelled();
    }

    @Test
    void bothHaveToWantIt() {
        alice.performCommand("marry Bob");
        alice.performCommand("marry Bob");
        assertFalse(plugin.areMarried(alice, bob));
        bob.performCommand("marry Alice");
        assertTrue(plugin.areMarried(alice, bob));
        assertTrue(plugin.areMarried(bob, alice));
    }

    @Test
    void nobodyCanMarryTwice() {
        marry();
        PlayerMock carol = server.addPlayer("Carol");
        alice.performCommand("marry Carol");
        carol.performCommand("marry Alice");
        assertFalse(plugin.areMarried(alice, carol));
        assertTrue(plugin.areMarried(alice, bob));
    }

    @Test
    void anOldProposalDoesNotBreakAMarriage() {
        PlayerMock carol = server.addPlayer("Carol");
        carol.performCommand("marry Alice");
        marry();
        alice.performCommand("marry Carol");
        assertFalse(plugin.areMarried(alice, carol));
    }

    @Test
    void oldProposalsAreForgotten() {
        PlayerMock carol = server.addPlayer("Carol");
        carol.performCommand("marry Alice");
        marry();
        bob.performCommand("divorce");
        alice.performCommand("marry Carol");
        assertFalse(plugin.areMarried(alice, carol));
        carol.performCommand("marry Alice");
        assertTrue(plugin.areMarried(alice, carol));
    }

    @Test
    void partnersCannotHurtEachOther() {
        assertTrue(canHit(alice, bob));
        marry();
        assertFalse(canHit(alice, bob));
        assertTrue(canHit(alice, server.addPlayer("Carol")));
    }

    @Test
    void partnersCanVisitEachOther() {
        marry();
        Location first = new Location(bob.getWorld(), 100, 70, 100);
        Location second = new Location(bob.getWorld(), 200, 70, 200);
        bob.setLocation(first);
        alice.performCommand("partner tp");
        assertEquals(first, alice.getLocation());
        bob.setLocation(second);
        alice.performCommand("partner tp");
        assertEquals(first, alice.getLocation());
        plugin.clock = Clock.offset(Clock.systemUTC(), Duration.ofMinutes(6));
        alice.performCommand("partner tp");
        assertEquals(second, alice.getLocation());
    }

    @Test
    void divorceEndsItForBoth() {
        marry();
        bob.performCommand("divorce");
        assertFalse(plugin.areMarried(alice, bob));
        assertTrue(canHit(alice, bob));
    }

    @Test
    void marriagesSurviveARestart() {
        marry();
        plugin.onDisable();
        MarryPlugin reloaded = plugin;
        reloaded.onEnable();
        assertTrue(reloaded.areMarried(bob, alice));
    }
}
