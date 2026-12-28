package com.leontab.deathswap;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DeathSwapPluginTest {

    private ServerMock server;
    private DeathSwapPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DeathSwapPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        alice.setOp(true);
        alice.performCommand("deathswap");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void start() {
        bob.performCommand("deathswap");
        alice.performCommand("deathswap start");
        assertTrue(plugin.isRunning());
    }

    private static boolean isWinner(PlayerMock player) {
        return player.getInventory().contains(Material.DIAMOND, 5);
    }

    @Test
    void playersSwapPlaces() {
        Location first = new Location(alice.getWorld(), 10, 60, 10);
        Location second = new Location(alice.getWorld(), 500, 70, 500);
        alice.setLocation(first);
        bob.setLocation(second);
        start();
        server.getScheduler().performTicks(299 * 20);
        assertEquals(first, alice.getLocation());
        server.getScheduler().performTicks(20);
        assertEquals(second, alice.getLocation());
        assertEquals(first, bob.getLocation());
        server.getScheduler().performTicks(300 * 20);
        assertEquals(first, alice.getLocation());
    }

    @Test
    void theLastOneAliveWins() {
        start();
        bob.setHealth(0);
        assertFalse(plugin.isRunning());
        assertTrue(isWinner(alice));
        assertFalse(isWinner(bob));
    }

    @Test
    void leavingIsLosing() {
        start();
        alice.disconnect();
        assertTrue(isWinner(bob));
    }

    @Test
    void twoPlayersAreNeeded() {
        alice.performCommand("deathswap start");
        assertFalse(plugin.isRunning());
    }
}
