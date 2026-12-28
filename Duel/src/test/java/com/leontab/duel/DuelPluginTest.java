package com.leontab.duel;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DuelPluginTest {

    private ServerMock server;
    private DuelPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DuelPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        bob.setLocation(alice.getLocation());
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void startDuel() {
        alice.performCommand("duel Bob");
        bob.performCommand("duel accept Alice");
        server.getScheduler().performTicks(6 * 20);
    }

    @Test
    void deadlyHitEndsTheDuelWithoutDeath() {
        bob.setHealth(15);
        bob.getInventory().addItem(new ItemStack(Material.DIAMOND));
        startDuel();
        assertTrue(plugin.isDueling(alice));

        bob.simulateDamage(100, alice);
        assertFalse(plugin.isDueling(alice));
        assertFalse(plugin.isDueling(bob));
        assertFalse(bob.isDead());
        assertEquals(15, bob.getHealth());
        assertTrue(bob.getInventory().contains(Material.DIAMOND));
    }

    @Test
    void acceptingNeedsAChallenge() {
        bob.performCommand("duel accept Alice");
        assertFalse(plugin.isDueling(bob));
    }

    @Test
    void nobodyIsHurtDuringTheCountdown() {
        alice.performCommand("duel Bob");
        bob.performCommand("duel accept Alice");
        bob.simulateDamage(5, alice);
        assertEquals(20, bob.getHealth());
    }

    @Test
    void strangersCannotInterfere() {
        PlayerMock stranger = server.addPlayer("Stranger");
        startDuel();
        bob.simulateDamage(5, stranger);
        assertEquals(20, bob.getHealth());
        stranger.simulateDamage(5, bob);
        assertEquals(20, stranger.getHealth());
        bob.simulateDamage(5, alice);
        assertEquals(15, bob.getHealth());
    }

    @Test
    void runningAwayLoses() {
        startDuel();
        bob.setLocation(bob.getLocation().add(100, 0, 0));
        server.getScheduler().performTicks(20);
        assertFalse(plugin.isDueling(alice));
    }

    @Test
    void loggingOutEndsTheDuel() {
        startDuel();
        bob.disconnect();
        assertFalse(plugin.isDueling(alice));
    }
}
