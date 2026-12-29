package com.leontab.anvilrain;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnvilRainPluginTest {

    private static final int FLOOR_Y = 100;

    private ServerMock server;
    private AnvilRainPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;
    private Location home;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(AnvilRainPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        alice.setOp(true);
        alice.setLocation(new Location(alice.getWorld(), 0, FLOOR_Y + 1, 0));
        alice.performCommand("anvilrain arena");
        home = new Location(alice.getWorld(), 200, 5, 200);
        alice.setLocation(home);
        bob.setLocation(home);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void start() {
        alice.performCommand("anvilrain");
        bob.performCommand("anvilrain");
        alice.performCommand("anvilrain start");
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
    void whoIsHitIsOut() {
        List<Entity> anvils = new ArrayList<>();
        plugin.dropper = place -> {
            assertEquals(FLOOR_Y + Arena.HEIGHT, place.getY());
            Entity anvil = alice.getWorld().spawnEntity(place, EntityType.ARMOR_STAND);
            anvils.add(anvil);
            return anvil;
        };
        start();
        server.getScheduler().performTicks(61);
        assertEquals(1, anvils.size());
        server.getScheduler().performTicks(6 * 20);
        assertTrue(anvils.size() > 13); // More and more of them
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(anvils.get(0), alice,
                EntityDamageEvent.DamageCause.FALLING_BLOCK, 5);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
        server.getScheduler().performOneTick();
        assertFalse(plugin.isPlaying(alice));
        assertTrue(bob.getInventory().contains(Material.DIAMOND, 5));
        assertTrue(anvils.stream().noneMatch(Entity::isValid));
    }

    @Test
    void floorIsRound() {
        assertEquals(Arena.FLOOR, floor(7, 0).getType());
        assertEquals(Material.AIR, floor(8, 0).getType());
        assertEquals(Material.AIR, floor(6, 6).getType());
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
        alice.performCommand("anvilrain arena");
        assertEquals(Material.OAK_PLANKS, house.getType());
        assertEquals(Material.AIR, alice.getWorld().getBlockAt(300, 99, 300).getType());
    }

    @Test
    void onePlayerIsNotEnough() {
        alice.performCommand("anvilrain");
        alice.performCommand("anvilrain start");
        assertFalse(plugin.isPlaying(alice));
    }
}
