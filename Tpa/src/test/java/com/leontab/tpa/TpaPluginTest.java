package com.leontab.tpa;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TpaPluginTest {

    private ServerMock server;
    private PlayerMock alice;
    private PlayerMock bob;
    private Location atAlice;
    private Location atBob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(TpaPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        atAlice = new Location(alice.getWorld(), 0, 60, 0);
        atBob = new Location(alice.getWorld(), 300, 60, 300);
        alice.setLocation(atAlice);
        bob.setLocation(atBob);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void acceptedRequestTeleportsTheAsker() {
        alice.performCommand("tpa Bob");
        bob.performCommand("tpaccept");
        server.getScheduler().performTicks(3 * 20);
        assertEquals(atBob, alice.getLocation());
        assertEquals(atBob, bob.getLocation());
    }

    @Test
    void tpahereTeleportsTheOtherPlayer() {
        alice.performCommand("tpahere Bob");
        bob.performCommand("tpaccept");
        server.getScheduler().performTicks(3 * 20);
        assertEquals(atAlice, bob.getLocation());
    }

    @Test
    void deniedRequestDoesNothing() {
        alice.performCommand("tpa Bob");
        bob.performCommand("tpdeny");
        bob.performCommand("tpaccept");
        server.getScheduler().performTicks(5 * 20);
        assertEquals(atAlice, alice.getLocation());
    }

    @Test
    void movingCancelsTheTeleport() {
        alice.performCommand("tpa Bob");
        bob.performCommand("tpaccept");
        alice.simulatePlayerMove(atAlice.clone().add(1, 0, 0));
        server.getScheduler().performTicks(5 * 20);
        assertEquals(1, alice.getLocation().getX());
    }
}
