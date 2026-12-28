package com.leontab.pinata;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PinataPluginTest {

    private ServerMock server;
    private PinataPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(PinataPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "pinata.manage", true);
        player.performCommand("pinata start");
        assertNotNull(plugin.getPinata());
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void hit() {
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(player, plugin.getPinata(),
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
    }

    private boolean isLying(Material type) {
        return player.getWorld().getEntities().stream()
                .anyMatch(entity -> entity instanceof Item item && item.getItemStack().getType() == type);
    }

    @Test
    void presentsFallOutAfterEnoughHits() {
        for (int i = 0; i < 19; i++) {
            hit();
        }
        assertEquals("§dPinata §f1", plugin.getPinata().getCustomName());
        assertFalse(isLying(Material.DIAMOND));
        hit();
        assertNull(plugin.getPinata());
        assertTrue(isLying(Material.DIAMOND));
        assertTrue(isLying(Material.CAKE));
    }

    @Test
    void otherDamageDoesNotCount() {
        EntityDamageEvent fall = new EntityDamageEvent(plugin.getPinata(), EntityDamageEvent.DamageCause.FALL, 100);
        server.getPluginManager().callEvent(fall);
        assertTrue(fall.isCancelled());
        assertEquals("§dPinata §f20", plugin.getPinata().getCustomName());
    }

    @Test
    void stoppingRemovesIt() {
        var pinata = plugin.getPinata();
        player.performCommand("pinata stop");
        assertNull(plugin.getPinata());
        assertFalse(pinata.isValid());
    }
}
