package com.leontab.laststand;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LastStandPluginTest {

    private ServerMock server;
    private LastStandPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LastStandPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void littleHealthMakesStrong() {
        assertEquals(1, plugin.factor(20), 0.001);
        assertEquals(1, plugin.factor(8), 0.001);
        assertEquals(1.2, plugin.factor(4.5), 0.001);
        assertEquals(1.4, plugin.factor(0.5), 0.001);
    }

    @Test
    void hitsAreHarder() {
        PlayerMock victim = server.addPlayer();
        player.setHealth(1);
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(player, victim,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 10);
        server.getPluginManager().callEvent(event);
        assertEquals(14, event.getDamage(), 0.001);
    }
}
