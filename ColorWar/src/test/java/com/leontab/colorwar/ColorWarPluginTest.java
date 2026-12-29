package com.leontab.colorwar;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ColorWarPluginTest {

    private static final int FLOOR_Y = 100;

    private ServerMock server;
    private ColorWarPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;
    private Location home;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ColorWarPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        alice.addAttachment(plugin, "colorwar.manage", true);
        alice.setLocation(new Location(alice.getWorld(), 0, FLOOR_Y + 1, 0));
        alice.performCommand("colorwar arena");
        home = new Location(alice.getWorld(), 200, 5, 200);
        alice.setLocation(home);
        bob.setLocation(home);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void start() {
        alice.performCommand("colorwar");
        bob.performCommand("colorwar");
        alice.performCommand("colorwar start");
        assertNotNull(plugin.teamOf(alice));
        assertNotNull(plugin.teamOf(bob));
        assertNotEquals(plugin.teamOf(alice), plugin.teamOf(bob));
    }

    private Material floor(int x, int z) {
        return alice.getWorld().getBlockAt(x, FLOOR_Y, z).getType();
    }

    private static void walk(PlayerMock player, int x, int z) {
        player.simulatePlayerMove(new Location(player.getWorld(), x + 0.5, FLOOR_Y + 1, z + 0.5));
    }

    @Test
    void walkingPaintsAndMorePaintWins() {
        start();
        walk(alice, 0, 0);
        walk(alice, 1, 0);
        walk(bob, 5, 5);
        assertEquals(plugin.teamOf(alice).floor, floor(0, 0));
        assertEquals(plugin.teamOf(bob).floor, floor(5, 5));
        server.getScheduler().performTicks(90 * 20);
        assertNull(plugin.teamOf(alice));
        assertTrue(alice.getInventory().contains(Material.DIAMOND, 3));
        assertFalse(bob.getInventory().contains(Material.DIAMOND));
        assertEquals(home, alice.getLocation());
        assertEquals(home, bob.getLocation());
        assertEquals(Material.WHITE_CONCRETE, floor(0, 0));
    }

    @Test
    void paintCanBePaintedOver() {
        start();
        walk(alice, 3, 3);
        walk(bob, 3, 3);
        assertEquals(plugin.teamOf(bob).floor, floor(3, 3));
    }

    @Test
    void nobodyWinsADraw() {
        start();
        server.getScheduler().performTicks(90 * 20);
        assertFalse(alice.getInventory().contains(Material.DIAMOND));
        assertFalse(bob.getInventory().contains(Material.DIAMOND));
    }

    @Test
    void fallingPutsYouBackOnTheFloor() {
        start();
        alice.simulatePlayerMove(new Location(alice.getWorld(), 14, FLOOR_Y - 3, 0));
        assertEquals(FLOOR_Y + 1, alice.getLocation().getBlockY());
        assertNotNull(plugin.teamOf(alice));
    }

    @Test
    void theOtherTeamCanPushButNotHurt() {
        start();
        EntityDamageByEntityEvent hit = new EntityDamageByEntityEvent(alice, bob,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5);
        server.getPluginManager().callEvent(hit);
        assertFalse(hit.isCancelled());
        assertEquals(0, hit.getDamage());
    }

    @Test
    void theGameEndsWhenATeamIsGone() {
        start();
        bob.disconnect();
        assertNull(plugin.teamOf(alice));
        assertEquals(home, alice.getLocation());
    }

    @Test
    void theArenaNeverReplacesOtherBlocks() {
        Block house = alice.getWorld().getBlockAt(305, FLOOR_Y, 300);
        house.setType(Material.OAK_PLANKS);
        alice.setLocation(new Location(alice.getWorld(), 300, FLOOR_Y + 1, 300));
        alice.performCommand("colorwar arena");
        assertEquals(Material.OAK_PLANKS, house.getType());
        assertEquals(Material.AIR, alice.getWorld().getBlockAt(300, FLOOR_Y, 300).getType());
    }
}
