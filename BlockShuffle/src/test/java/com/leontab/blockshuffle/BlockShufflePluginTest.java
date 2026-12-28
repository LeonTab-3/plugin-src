package com.leontab.blockshuffle;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlockShufflePluginTest {

    private ServerMock server;
    private BlockShufflePlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BlockShufflePlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        alice.setOp(true);
        // High in the air, so that nobody stands on the right block by chance
        alice.setLocation(new Location(alice.getWorld(), 0, 100, 0));
        bob.setLocation(new Location(bob.getWorld(), 50, 100, 0));
        alice.performCommand("blockshuffle");
        bob.performCommand("blockshuffle");
        alice.performCommand("blockshuffle start");
        assertTrue(plugin.isRunning());
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void findBlock(PlayerMock player) {
        player.getLocation().subtract(0, 1, 0).getBlock().setType(plugin.blockOf(player));
        server.getScheduler().performTicks(20);
        player.getLocation().subtract(0, 1, 0).getBlock().setType(Material.AIR);
    }

    @Test
    void whoeverIsTooSlowIsOut() {
        findBlock(alice);
        assertNull(plugin.blockOf(alice));
        assertNotNull(plugin.blockOf(bob));
        server.getScheduler().performTicks(300 * 20);
        assertFalse(plugin.isRunning());
        assertTrue(alice.getInventory().contains(Material.DIAMOND, 5));
        assertFalse(bob.getInventory().contains(Material.DIAMOND));
    }

    @Test
    void theNextRoundBeginsWhenEveryoneIsDone() {
        findBlock(alice);
        findBlock(bob);
        assertTrue(plugin.isRunning());
        assertNotNull(plugin.blockOf(alice));
        assertNotNull(plugin.blockOf(bob));
    }

    @Test
    void everyoneStaysWhenNobodyMakesIt() {
        server.getScheduler().performTicks(300 * 20);
        assertTrue(plugin.isRunning());
        assertNotNull(plugin.blockOf(alice));
        assertNotNull(plugin.blockOf(bob));
    }

    @Test
    void leavingIsLosing() {
        bob.disconnect();
        assertFalse(plugin.isRunning());
        assertTrue(alice.getInventory().contains(Material.DIAMOND, 5));
    }
}
