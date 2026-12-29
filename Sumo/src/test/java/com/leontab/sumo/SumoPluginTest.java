package com.leontab.sumo;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SumoPluginTest {

    private static final int FLOOR_Y = 100;

    private ServerMock server;
    private SumoPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;
    private Location home;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SumoPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        alice.setOp(true);
        alice.setLocation(new Location(alice.getWorld(), 0, FLOOR_Y + 1, 0));
        alice.performCommand("sumo arena");
        home = new Location(alice.getWorld(), 200, 5, 200);
        alice.setLocation(home);
        bob.setLocation(home);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void start() {
        alice.performCommand("sumo");
        bob.performCommand("sumo");
        alice.performCommand("sumo start");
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

    private EntityDamageByEntityEvent hit(Player attacker, Player victim) {
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(attacker, victim,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5);
        server.getPluginManager().callEvent(event);
        return event;
    }

    @Test
    void hitsOnlyPush() {
        start();
        EntityDamageByEntityEvent event = hit(alice, bob);
        assertFalse(event.isCancelled());
        assertEquals(0, event.getDamage());
        alice.getInventory().setItemInMainHand(new ItemStack(Material.STICK));
        assertTrue(hit(alice, bob).isCancelled());
    }

    @Test
    void hitsOutsideOfTheGameAreNormal() {
        assertEquals(5, hit(alice, bob).getDamage());
    }

    @Test
    void theArenaShrinksAndComesBack() {
        start();
        assertEquals(Arena.FLOOR, floor(6, 0).getType());
        server.getScheduler().performTicks(20 * 20);
        assertEquals(Material.AIR, floor(6, 0).getType());
        assertEquals(Arena.FLOOR, floor(5, 0).getType());
        server.getScheduler().performTicks(200 * 20);
        assertEquals(Material.AIR, floor(3, 0).getType());
        assertEquals(Arena.FLOOR, floor(2, 0).getType());
        alice.performCommand("sumo stop");
        assertEquals(Arena.FLOOR, floor(6, 0).getType());
        assertEquals(home, bob.getLocation());
    }

    @Test
    void floorIsRound() {
        assertEquals(Arena.FLOOR, floor(6, 0).getType());
        assertEquals(Material.AIR, floor(7, 0).getType());
        assertEquals(Material.AIR, floor(5, 5).getType());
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
        alice.performCommand("sumo arena");
        assertEquals(Material.OAK_PLANKS, house.getType());
        assertEquals(Material.AIR, alice.getWorld().getBlockAt(300, 99, 300).getType());
    }

    @Test
    void onePlayerIsNotEnough() {
        alice.performCommand("sumo");
        alice.performCommand("sumo start");
        assertFalse(plugin.isPlaying(alice));
    }
}
