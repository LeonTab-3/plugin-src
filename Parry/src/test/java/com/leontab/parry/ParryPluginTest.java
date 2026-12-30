package com.leontab.parry;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ParryPluginTest {

    private ServerMock server;
    private ParryPlugin plugin;
    private PlayerMock player;
    private PlayerMock enemy;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ParryPlugin.class);
        player = server.addPlayer("Player");
        enemy = server.addPlayer("Enemy");
        player.getInventory().setItemInMainHand(new ItemStack(Material.IRON_SWORD));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private EntityDamageByEntityEvent hit() {
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(enemy, player,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5);
        server.getPluginManager().callEvent(event);
        return event;
    }

    @Test
    void theHitGoesBack() {
        assertFalse(hit().isCancelled());
        server.getPluginManager().callEvent(new PlayerToggleSneakEvent(player, true));
        assertTrue(hit().isCancelled());
        assertEquals("§aParried!", player.nextMessage());
        assertEquals(18, enemy.getHealth());
    }

    @Test
    void theMomentHasToBeRight() {
        UUID id = player.getUniqueId();
        plugin.begin(id, 10_000);
        assertTrue(plugin.parries(id, 10_300));
        assertFalse(plugin.parries(id, 10_301));
        plugin.begin(id, 12_000); // Too early for the next try
        assertFalse(plugin.parries(id, 12_100));
        plugin.begin(id, 13_000);
        assertTrue(plugin.parries(id, 13_100));
    }
}
