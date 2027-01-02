package com.leontab.revenge;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Snowball;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RevengePluginTest {

    private ServerMock server;
    private RevengePlugin plugin;
    private PlayerMock player;
    private PlayerMock enemy;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(RevengePlugin.class);
        player = server.addPlayer("Player");
        enemy = server.addPlayer("Enemy");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private double hit(PlayerMock attacker, PlayerMock victim) {
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(attacker, victim,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 10);
        server.getPluginManager().callEvent(event);
        return event.getDamage();
    }

    @Test
    void theVictimIsStronger() {
        assertEquals(10, hit(player, enemy));
        plugin.died(player, enemy);
        assertEquals("§cTake revenge! You are stronger against Enemy now.", player.nextMessage());
        assertEquals(12, hit(player, enemy));
        assertEquals(10, hit(enemy, player));
        plugin.died(enemy, player);
        assertEquals("§4Player took revenge on Enemy!", player.nextMessage());
        assertEquals(10, hit(player, enemy));
    }

    @Test
    void thrownThingsAreStrongerToo() {
        plugin.died(player, enemy);
        Snowball arrow = player.getWorld().spawn(player.getLocation(), Snowball.class);
        arrow.setShooter(player);
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(arrow, enemy,
                EntityDamageEvent.DamageCause.PROJECTILE, 10);
        server.getPluginManager().callEvent(event);
        assertEquals(12, event.getDamage());
    }
}
