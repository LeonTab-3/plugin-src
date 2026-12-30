package com.leontab.respawnshield;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RespawnShieldPluginTest {

    private ServerMock server;
    private RespawnShieldPlugin plugin;
    private PlayerMock player;
    private PlayerMock enemy;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(RespawnShieldPlugin.class);
        player = server.addPlayer("Player");
        enemy = server.addPlayer("Enemy");
        plugin.protect(player);
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean canHit(PlayerMock from, PlayerMock to) {
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(from, to,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void theShieldEnds() {
        assertFalse(canHit(enemy, player));
        server.getScheduler().performTicks(120);
        assertEquals("§eYour shield is gone.", player.nextMessage());
        assertTrue(canHit(enemy, player));
    }

    @Test
    void attackersLoseIt() {
        assertTrue(canHit(player, enemy));
        assertEquals("§eYou attacked somebody. Your shield is gone.", player.nextMessage());
        assertTrue(canHit(enemy, player));
    }
}
