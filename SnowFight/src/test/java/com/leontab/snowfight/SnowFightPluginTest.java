package com.leontab.snowfight;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SnowFightPluginTest {

    private ServerMock server;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        SnowFightPlugin plugin = MockBukkit.load(SnowFightPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        alice.addAttachment(plugin, "snowfight.manage", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void hit(Player thrower, Player victim) {
        Snowball ball = (Snowball) thrower.getWorld().spawnEntity(thrower.getLocation(), EntityType.SNOWBALL);
        ball.setShooter(thrower);
        ball.setVelocity(new Vector(2, 0, 0));
        server.getPluginManager().callEvent(new ProjectileHitEvent(ball, victim));
    }

    private void waitSeconds(int seconds) {
        server.getScheduler().performTicks(seconds * 20L);
    }

    @Test
    void mostHitsWin() {
        alice.performCommand("snowfight start");
        assertTrue(bob.getInventory().contains(Material.SNOWBALL, 16));
        hit(alice, bob);
        hit(alice, bob);
        hit(bob, alice);
        hit(bob, bob);
        assertEquals(0.6, bob.getVelocity().getX(), 0.001);
        waitSeconds(180);
        assertTrue(alice.getInventory().contains(Material.DIAMOND, 3));
        assertFalse(bob.getInventory().contains(Material.DIAMOND));
    }

    @Test
    void hitsOnlyCountDuringAFight() {
        hit(alice, bob);
        assertNull(alice.nextMessage());
        alice.performCommand("snowfight start");
        hit(alice, bob);
        alice.performCommand("snowfight stop");
        waitSeconds(200);
        assertFalse(alice.getInventory().contains(Material.DIAMOND));
    }

    @Test
    void deadWinnersFindTheRewardOnTheGround() {
        alice.performCommand("snowfight start");
        hit(alice, bob);
        alice.setHealth(0);
        waitSeconds(180);
        assertFalse(alice.getInventory().contains(Material.DIAMOND));
        assertTrue(alice.getWorld().getEntitiesByClass(Item.class).stream()
                .anyMatch(item -> item.getItemStack().getType() == Material.DIAMOND));
    }
}
