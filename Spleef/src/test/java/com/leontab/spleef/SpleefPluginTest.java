package com.leontab.spleef;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpleefPluginTest {

    private static final int FLOOR_Y = 100;

    private ServerMock server;
    private SpleefPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;
    private Location home;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SpleefPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        alice.setOp(true);
        alice.setLocation(new Location(alice.getWorld(), 0, FLOOR_Y + 1, 0));
        alice.performCommand("spleef arena");
        home = new Location(alice.getWorld(), 200, 5, 200);
        alice.setLocation(home);
        bob.setLocation(home);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void start() {
        alice.performCommand("spleef");
        bob.performCommand("spleef");
        alice.performCommand("spleef start");
        assertTrue(plugin.isPlaying(alice));
        assertTrue(plugin.isPlaying(bob));
    }

    private Block floor(int x, int z) {
        return alice.getWorld().getBlockAt(x, FLOOR_Y, z);
    }

    private static void fall(PlayerMock player) {
        player.simulatePlayerMove(player.getLocation().clone().subtract(0, 3, 0));
    }

    @Test
    void lastPlayerWinsAndEveryoneGoesBack() {
        start();
        assertNotEquals(home, bob.getLocation());
        fall(alice);
        assertFalse(plugin.isPlaying(alice));
        assertFalse(plugin.isPlaying(bob));
        assertTrue(bob.getInventory().contains(Material.DIAMOND, 5));
        assertFalse(alice.getInventory().contains(Material.DIAMOND));
        assertEquals(home, bob.getLocation());
        assertEquals(home, alice.getLocation());
    }

    @Test
    void touchedSnowBreaksAndComesBack() {
        start();
        server.getPluginManager().callEvent(
                new BlockDamageEvent(bob, floor(3, 3), BlockFace.UP, new ItemStack(Material.AIR), false));
        assertEquals(Material.AIR, floor(3, 3).getType());
        alice.performCommand("spleef stop");
        assertEquals(Material.SNOW_BLOCK, floor(3, 3).getType());
        assertEquals(home, bob.getLocation());
    }

    @Test
    void floorIsRound() {
        assertEquals(Material.SNOW_BLOCK, floor(10, 0).getType());
        assertEquals(Material.AIR, floor(11, 0).getType());
        assertEquals(Material.AIR, floor(8, 8).getType());
    }

    @Test
    void leavingEndsTheGame() {
        start();
        alice.disconnect();
        assertTrue(bob.getInventory().contains(Material.DIAMOND, 5));
    }

    @Test
    void arenaNeverReplacesOtherBlocks() {
        Block house = alice.getWorld().getBlockAt(305, 98, 300);
        house.setType(Material.OAK_PLANKS);
        alice.setLocation(new Location(alice.getWorld(), 300, 100, 300));
        alice.performCommand("spleef arena");
        assertEquals(Material.OAK_PLANKS, house.getType());
        assertEquals(Material.AIR, alice.getWorld().getBlockAt(300, 99, 300).getType());
    }

    @Test
    void onePlayerIsNotEnough() {
        alice.performCommand("spleef");
        alice.performCommand("spleef start");
        assertFalse(plugin.isPlaying(alice));
    }
}
