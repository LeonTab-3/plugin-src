package com.leontab.onearrow;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Arrow;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.*;

class OneArrowPluginTest {

    private ServerMock server;
    private OneArrowPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;
    private Location home;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(OneArrowPlugin.class);
        server.getScheduler().performOneTick();
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        alice.addAttachment(plugin, "onearrow.manage", true);
        alice.teleport(new Location(alice.getWorld(), 50, 5, 50));
        alice.performCommand("onearrow addspawn");
        home = new Location(alice.getWorld(), 1, 5, 1);
        alice.teleport(home);
        bob.teleport(home);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void start() {
        alice.performCommand("onearrow");
        bob.performCommand("onearrow");
        alice.performCommand("onearrow start");
    }

    private void aliceKillsBob() {
        bob.setKiller(alice);
        bob.setHealth(0);
        bob.respawn();
        server.getScheduler().performOneTick();
    }

    private EntityDamageByEntityEvent arrowHits(PlayerMock shooter, PlayerMock victim) {
        // MockBukkit has no arrows, so this one only knows who shot it
        Arrow arrow = (Arrow) Proxy.newProxyInstance(Arrow.class.getClassLoader(), new Class<?>[]{Arrow.class},
                (proxy, method, args) -> method.getName().equals("getShooter") ? shooter : null);
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(arrow, victim,
                EntityDamageEvent.DamageCause.PROJECTILE, 2);
        server.getPluginManager().callEvent(event);
        return event;
    }

    @Test
    void everyKillGivesAnArrow() {
        start();
        assertEquals(50, alice.getLocation().getBlockX());
        assertTrue(alice.getInventory().contains(Material.BOW));
        aliceKillsBob();
        assertTrue(alice.getInventory().contains(Material.ARROW, 2));
        assertFalse(bob.getInventory().contains(Material.ARROW, 2));
        assertTrue(bob.getInventory().contains(Material.ARROW, 1));
    }

    @Test
    void arrowsKillOnlyInTheGame() {
        assertEquals(2, arrowHits(alice, bob).getDamage());
        start();
        assertTrue(arrowHits(alice, bob).getDamage() >= 1000);
        assertTrue(arrowHits(alice, alice).isCancelled());
    }

    @Test
    void enoughKillsWin() {
        start();
        for (int i = 0; i < 9; i++) {
            aliceKillsBob();
        }
        assertTrue(plugin.isRunning());
        aliceKillsBob();
        assertFalse(plugin.isRunning());
        assertTrue(alice.getInventory().contains(Material.DIAMOND, 5));
        assertFalse(alice.getInventory().contains(Material.BOW));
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
    void leavingTakesTheWeaponsAway() {
        start();
        bob.disconnect();
        assertTrue(bob.getInventory().isEmpty());
        assertFalse(plugin.isRunning());
        assertTrue(alice.getInventory().contains(Material.DIAMOND, 5));
    }
}
