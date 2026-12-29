package com.leontab.gungame;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GunGamePluginTest {

    private ServerMock server;
    private GunGamePlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;
    private Location home;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(GunGamePlugin.class);
        server.getScheduler().performOneTick();
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        alice.addAttachment(plugin, "gungame.manage", true);
        alice.teleport(new Location(alice.getWorld(), 50, 5, 50));
        alice.performCommand("gungame addspawn");
        home = new Location(alice.getWorld(), 1, 5, 1);
        alice.teleport(home);
        bob.teleport(home);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void start() {
        alice.performCommand("gungame");
        bob.performCommand("gungame");
        alice.performCommand("gungame start");
    }

    private void aliceKillsBob() {
        bob.setKiller(alice);
        bob.setHealth(0);
        bob.respawn();
        server.getScheduler().performOneTick();
    }

    @Test
    void everyKillGivesTheNextWeapon() {
        start();
        assertEquals(50, alice.getLocation().getBlockX());
        assertEquals(Material.NETHERITE_SWORD, alice.getInventory().getItem(0).getType());
        aliceKillsBob();
        assertEquals(Material.DIAMOND_SWORD, alice.getInventory().getItem(0).getType());
        assertEquals(Material.NETHERITE_SWORD, bob.getInventory().getItem(0).getType());
        assertEquals(50, bob.getLocation().getBlockX());
    }

    @Test
    void aKillWithTheLastWeaponWins() {
        start();
        for (int i = 0; i < 8; i++) {
            aliceKillsBob();
        }
        assertEquals(Material.STICK, alice.getInventory().getItem(0).getType());
        assertTrue(plugin.isRunning());
        aliceKillsBob();
        assertFalse(plugin.isRunning());
        assertTrue(alice.getInventory().contains(Material.DIAMOND, 5));
        assertFalse(alice.getInventory().contains(Material.STICK));
        assertTrue(bob.getInventory().isEmpty());
        assertEquals(home, alice.getLocation());
    }

    @Test
    void nobodyCanJoinWithItems() {
        bob.getInventory().addItem(new ItemStack(Material.DIRT));
        start();
        assertFalse(plugin.isRunning());
        assertTrue(bob.getInventory().contains(Material.DIRT));
    }

    @Test
    void leavingTakesTheWeaponAway() {
        start();
        bob.disconnect();
        assertTrue(bob.getInventory().isEmpty());
        assertFalse(plugin.isRunning());
        assertTrue(alice.getInventory().contains(Material.DIAMOND, 5));
    }

    @Test
    void armorStandsCannotTakeTheWeapon() {
        start();
        ArmorStand stand = (ArmorStand) alice.getWorld().spawnEntity(alice.getLocation(), EntityType.ARMOR_STAND);
        PlayerArmorStandManipulateEvent event = new PlayerArmorStandManipulateEvent(alice, stand,
                alice.getInventory().getItem(0), new ItemStack(Material.AIR), EquipmentSlot.HAND);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
    }
}
