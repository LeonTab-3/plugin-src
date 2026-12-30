package com.leontab.bandage;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BandagePluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        BandagePlugin plugin = MockBukkit.load(BandagePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "bandage.give", true);
        player.performCommand("bandage");
        player.nextMessage();
        player.setHealth(5);
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItem(0), null, BlockFace.SELF, EquipmentSlot.HAND));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void itHealsSlowly() {
        server.getScheduler().performTicks(60);
        assertEquals(8, player.getHealth());
        server.getScheduler().performTicks(400);
        assertEquals(13, player.getHealth());
    }

    @Test
    void aHitStopsIt() {
        server.getPluginManager().callEvent(new EntityDamageByEntityEvent(server.addPlayer(), player,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1));
        assertEquals("§cThe bandage is torn.", player.nextMessage());
        server.getScheduler().performTicks(100);
        assertEquals(5, player.getHealth());
    }
}
