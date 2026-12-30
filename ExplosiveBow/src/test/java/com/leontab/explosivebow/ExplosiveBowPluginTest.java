package com.leontab.explosivebow;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExplosiveBowPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        ExplosiveBowPlugin plugin = MockBukkit.load(ExplosiveBowPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "explosivebow.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean shoot() {
        Entity arrow = player.getWorld().spawnEntity(player.getLocation(), EntityType.ARROW);
        EntityShootBowEvent event = new EntityShootBowEvent(player, player.getInventory().getItem(0),
                new ItemStack(Material.ARROW), arrow, EquipmentSlot.HAND, 1, true);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void itNeedsABreak() {
        player.performCommand("explosivebow");
        assertTrue(shoot());
        assertFalse(shoot());
    }

    @Test
    void normalBowsStayNormal() {
        player.getInventory().setItem(0, new ItemStack(Material.BOW));
        assertTrue(shoot());
        assertTrue(shoot());
    }
}
