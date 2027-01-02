package com.leontab.treasuremaps;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Item;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TreasureMapsPluginTest {

    private ServerMock server;
    private TreasureMapsPlugin plugin;
    private PlayerMock player;
    private Location place;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(TreasureMapsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "treasuremaps.give", true);
        player.performCommand("treasuremap");
        player.nextMessage();
        place = plugin.placeOf(player.getInventory().getItemInMainHand());
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void read() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItemInMainHand(), null, BlockFace.SELF, EquipmentSlot.HAND));
    }

    @Test
    void theMapShowsTheWay() {
        double distance = Math.hypot(place.getX() - player.getLocation().getX(),
                place.getZ() - player.getLocation().getZ());
        assertTrue(distance > 97 && distance < 403, "" + distance);
        player.setLocation(new Location(player.getWorld(), place.getX() - 50 + 0.5, 5, place.getZ() + 0.5));
        read();
        assertEquals("§6The treasure lies 50 blocks to the east.", player.nextMessage());
        player.setLocation(new Location(player.getWorld(), place.getX(), 5, place.getZ()));
        read();
        assertEquals("§6The treasure is under your feet!", player.nextMessage());
    }

    @Test
    void diggingFindsItOnce() {
        Block near = player.getWorld().getBlockAt(place.getBlockX() + 1, 4, place.getBlockZ());
        server.getPluginManager().callEvent(new BlockBreakEvent(near.getRelative(4, 0, 0), player));
        assertNull(player.nextMessage());
        server.getPluginManager().callEvent(new BlockBreakEvent(near, player));
        assertEquals("§6Player has found a treasure!", player.nextMessage());
        assertFalse(player.getInventory().contains(Material.PAPER));
        assertEquals(3, player.getWorld().getEntitiesByClass(Item.class).size());
    }

    @Test
    void theMapInTheOtherHandIsUsedUp() {
        player.getInventory().setItemInOffHand(player.getInventory().getItemInMainHand());
        player.getInventory().setItemInMainHand(null);
        Block near = player.getWorld().getBlockAt(place.getBlockX() + 1, 4, place.getBlockZ());
        server.getPluginManager().callEvent(new BlockBreakEvent(near, player));
        assertEquals("§6Player has found a treasure!", player.nextMessage());
        server.getPluginManager().callEvent(new BlockBreakEvent(near, player));
        assertNull(player.nextMessage());
    }
}
