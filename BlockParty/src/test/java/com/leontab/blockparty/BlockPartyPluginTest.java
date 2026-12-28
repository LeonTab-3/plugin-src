package com.leontab.blockparty;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BlockPartyPluginTest {

    private static final int FLOOR_Y = 100;

    private ServerMock server;
    private BlockPartyPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;
    private Location home;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BlockPartyPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        alice.setOp(true);
        alice.setLocation(new Location(alice.getWorld(), 0, FLOOR_Y + 1, 0));
        alice.performCommand("blockparty arena");
        home = new Location(alice.getWorld(), 200, 5, 200);
        alice.setLocation(home);
        bob.setLocation(home);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void start() {
        alice.performCommand("blockparty");
        bob.performCommand("blockparty");
        alice.performCommand("blockparty start");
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
    void onlyTheRightColorStays() {
        start();
        server.getScheduler().performTicks(60);
        Material color = plugin.getColor();
        assertNotNull(color);
        assertTrue(colorsOnTheFloor() > 1);
        server.getScheduler().performTicks(6 * 20);
        assertEquals(1, colorsOnTheFloor());
        server.getScheduler().performTicks(60);
        assertTrue(colorsOnTheFloor() > 1);
        alice.performCommand("blockparty stop");
        server.getScheduler().performTicks(400);
        assertEquals(home, bob.getLocation());
        assertTrue(colorsOnTheFloor() > 1);
    }

    private long colorsOnTheFloor() {
        Set<Material> colors = new HashSet<>();
        for (int x = -12; x <= 12; x++) {
            for (int z = -12; z <= 12; z++) {
                colors.add(floor(x, z).getType());
            }
        }
        colors.remove(Material.AIR);
        return colors.size();
    }

    @Test
    void floorIsRound() {
        assertTrue(Arena.COLORS.contains(floor(12, 0).getType()));
        assertEquals(Material.AIR, floor(13, 0).getType());
        assertEquals(Material.AIR, floor(10, 10).getType());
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
        alice.performCommand("blockparty arena");
        assertEquals(Material.OAK_PLANKS, house.getType());
        assertEquals(Material.AIR, alice.getWorld().getBlockAt(300, 99, 300).getType());
    }

    @Test
    void onePlayerIsNotEnough() {
        alice.performCommand("blockparty");
        alice.performCommand("blockparty start");
        assertFalse(plugin.isPlaying(alice));
    }
}
