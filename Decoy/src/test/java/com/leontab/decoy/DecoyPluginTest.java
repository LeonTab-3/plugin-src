package com.leontab.decoy;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DecoyPluginTest {

    private ServerMock server;
    private DecoyPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DecoyPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "decoy.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void monstersRunToIt() {
        Zombie zombie = player.getWorld().spawn(player.getLocation().add(5, 0, 0), Zombie.class);
        ArmorStand stand = plugin.place(player, player.getLocation());
        assertEquals(stand, zombie.getTarget());
        assertEquals("Player", stand.getCustomName());
        server.getScheduler().performTicks(400);
        assertTrue(stand.isDead());
    }

    @Test
    void playersBreakIt() {
        ArmorStand stand = plugin.place(player, player.getLocation());
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(player, stand,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
        assertTrue(stand.isDead());
    }
}
