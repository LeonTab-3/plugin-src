package com.leontab.gravitygun;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GravityGunPluginTest {

    private ServerMock server;
    private GravityGunPlugin plugin;
    private PlayerMock player;
    private Entity cow;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(GravityGunPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "gravitygun.give", true);
        player.performCommand("gravitygun");
        player.getInventory().setHeldItemSlot(0);
        player.setLocation(new Location(player.getWorld(), 0, 5, 0, 0, 0));
        cow = player.getWorld().spawnEntity(new Location(player.getWorld(), 10, 5, 0), EntityType.COW);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void mobsFloatAndFly() {
        assertTrue(plugin.pickUp(player, cow));
        assertFalse(cow.hasGravity());
        server.getScheduler().performOneTick();
        assertTrue(cow.getVelocity().getX() < 0);
        plugin.letGo(player, true);
        assertTrue(cow.hasGravity());
        assertEquals(1.8, cow.getVelocity().getZ(), 0.01);
    }

    @Test
    void playersCannotBePickedUp() {
        assertFalse(plugin.pickUp(player, server.addPlayer()));
    }

    @Test
    void anotherItemInTheHandLetsGo() {
        plugin.pickUp(player, cow);
        player.getInventory().setHeldItemSlot(1);
        server.getScheduler().performOneTick();
        assertTrue(cow.hasGravity());
    }
}
