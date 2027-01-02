package com.leontab.phoenixfeather;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PhoenixFeatherPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        PhoenixFeatherPlugin plugin = MockBukkit.load(PhoenixFeatherPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "phoenixfeather.give", true);
        player.performCommand("phoenixfeather");
        player.nextMessage();
        player.setHealth(4);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean isSaved(double damage) {
        EntityDamageEvent event = new EntityDamageEvent(player, EntityDamageEvent.DamageCause.FALL, damage);
        server.getPluginManager().callEvent(event);
        return event.isCancelled();
    }

    @Test
    void itSavesOnce() {
        assertFalse(isSaved(3));
        assertTrue(isSaved(4));
        assertEquals(10, player.getHealth());
        assertEquals("§6The phoenix feather saved you.", player.nextMessage());
        assertFalse(isSaved(30));
    }

    @Test
    void theOtherHandCounts() {
        ItemStack feather = player.getInventory().getItem(0);
        player.getInventory().setItem(0, null);
        player.getInventory().setItemInOffHand(feather);
        assertTrue(isSaved(4));
        assertFalse(isSaved(30));
    }
}
