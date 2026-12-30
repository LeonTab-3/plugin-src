package com.leontab.creeperfireworks;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CreeperFireworksPluginTest {

    private ServerMock server;
    private CreeperFireworksPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(CreeperFireworksPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean hurts() {
        Entity creeper = player.getWorld().spawnEntity(player.getLocation(), EntityType.CREEPER);
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(creeper, player,
                EntityDamageEvent.DamageCause.ENTITY_EXPLOSION, 10);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void theOwnerDecidesWhetherItHurts() {
        assertTrue(hurts());
        plugin.getConfig().set("hurts", false);
        assertFalse(hurts());
    }

    @Test
    void theEffectsHaveColors() {
        assertEquals(2, CreeperFireworksPlugin.createEffect().getColors().size());
    }
}
