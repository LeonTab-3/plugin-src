package com.leontab.recallscroll;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RecallScrollPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        RecallScrollPlugin plugin = MockBukkit.load(RecallScrollPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "recallscroll.give", true);
        player.performCommand("recallscroll");
        player.nextMessage();
        player.setLocation(player.getLocation().add(200, 0, 0));
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItemInMainHand(), null, BlockFace.SELF, EquipmentSlot.HAND));
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void whoStandsStillGetsHome() {
        server.getScheduler().performTicks(99);
        assertTrue(player.getInventory().contains(Material.PAPER));
        server.getScheduler().performTicks(2);
        assertEquals("§aWelcome home!", player.nextMessage());
        assertFalse(player.getInventory().contains(Material.PAPER));
        assertTrue(player.getLocation().distance(player.getWorld().getSpawnLocation()) < 1);
    }

    @Test
    void walkingStopsIt() {
        Location from = player.getLocation();
        server.getPluginManager().callEvent(new PlayerMoveEvent(player, from, from.clone().add(1, 0, 0)));
        assertEquals("§cYou were disturbed. The scroll is still there.", player.nextMessage());
        server.getScheduler().performTicks(200);
        assertTrue(player.getInventory().contains(Material.PAPER));
    }

    @Test
    void theOtherHandCounts() {
        player.getInventory().setItemInOffHand(player.getInventory().getItemInMainHand());
        player.getInventory().setItemInMainHand(null);
        server.getScheduler().performTicks(101);
        assertEquals("§aWelcome home!", player.nextMessage());
        assertTrue(player.getInventory().getItemInOffHand().getType().isAir());
    }
}
