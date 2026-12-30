package com.leontab.oldcombat;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OldCombatPluginTest {

    private ServerMock server;
    private OldCombatPlugin plugin;
    private PlayerMock player;
    private PlayerMock enemy;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(OldCombatPlugin.class);
        player = server.addPlayer("Player");
        enemy = server.addPlayer("Enemy");
        player.registerAttribute(Attribute.GENERIC_ATTACK_SPEED);
        enemy.registerAttribute(Attribute.GENERIC_ATTACK_SPEED);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private EntityDamageByEntityEvent hit(EntityDamageEvent.DamageCause cause) {
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(player, enemy, cause, 9);
        server.getPluginManager().callEvent(event);
        return event;
    }

    @Test
    void theSpeedGoesBack() {
        plugin.makeFast(player);
        assertEquals(24, player.getAttribute(Attribute.GENERIC_ATTACK_SPEED).getBaseValue());
        server.getPluginManager().disablePlugin(plugin);
        assertEquals(4, player.getAttribute(Attribute.GENERIC_ATTACK_SPEED).getBaseValue());
    }

    @Test
    void axesAreWeakerAndNothingSweeps() {
        assertTrue(hit(EntityDamageEvent.DamageCause.ENTITY_SWEEP_ATTACK).isCancelled());
        assertEquals(9, hit(EntityDamageEvent.DamageCause.ENTITY_ATTACK).getDamage());
        player.getInventory().setItemInMainHand(new ItemStack(Material.IRON_AXE));
        assertEquals(6, hit(EntityDamageEvent.DamageCause.ENTITY_ATTACK).getDamage());
    }
}
