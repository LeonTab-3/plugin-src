package com.leontab.pockettotem;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PocketTotemPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        PocketTotemPlugin plugin = MockBukkit.load(PocketTotemPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "pockettotem.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean survives(EquipmentSlot hand) {
        EntityResurrectEvent event = new EntityResurrectEvent(player, hand);
        event.setCancelled(hand == null); // The server does the same
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void everyTotemSavesOnce() {
        player.getInventory().setItem(20, new ItemStack(Material.TOTEM_OF_UNDYING));
        assertTrue(survives(null));
        assertFalse(player.getInventory().contains(Material.TOTEM_OF_UNDYING));
        assertFalse(survives(null));
    }

    @Test
    void theTotemInTheHandIsUsedFirst() {
        player.getInventory().setItem(20, new ItemStack(Material.TOTEM_OF_UNDYING));
        assertTrue(survives(EquipmentSlot.OFF_HAND));
        assertTrue(player.getInventory().contains(Material.TOTEM_OF_UNDYING));
    }
}
