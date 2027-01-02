package com.leontab.conveyorbelt;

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
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConveyorBeltPluginTest {

    private ServerMock server;
    private ConveyorBeltPlugin plugin;
    private PlayerMock player;
    private Block block;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ConveyorBeltPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "conveyorbelt.give", true);
        player.performCommand("conveyorbelt");
        block = player.getWorld().getBlockAt(2, 10, 2);
        block.setType(Material.BLACK_GLAZED_TERRACOTTA);
        player.setLocation(new Location(player.getWorld(), 2, 10, 5, 90, 0));
        server.getPluginManager().callEvent(new BlockPlaceEvent(block, block.getState(),
                block.getRelative(BlockFace.DOWN), player.getInventory().getItemInMainHand(), player, true,
                EquipmentSlot.HAND));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theBeltGoesWhereThePlayerLooks() {
        assertEquals(BlockFace.WEST, plugin.wayOf(block));
        assertEquals(BlockFace.SOUTH, ConveyorBeltPlugin.faceOf(0));
        assertEquals(BlockFace.NORTH, ConveyorBeltPlugin.faceOf(-170));
        assertEquals(BlockFace.EAST, ConveyorBeltPlugin.faceOf(-90));
    }

    @Test
    void itPushesForwardAndToTheMiddle() {
        Vector push = plugin.push(new Location(player.getWorld(), 2.5, 11, 2.1), BlockFace.WEST, 0);
        assertEquals(-0.15, push.getX(), 0.001);
        assertEquals(0.08, push.getZ(), 0.001);
    }

    @Test
    void anEmptyHandTurnsIt() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, null, block,
                BlockFace.UP, EquipmentSlot.HAND));
        assertEquals(BlockFace.NORTH, plugin.wayOf(block));
    }

    @Test
    void breakingGivesTheBeltBack() {
        BlockBreakEvent event = new BlockBreakEvent(block, player);
        server.getPluginManager().callEvent(event);
        assertFalse(event.isDropItems());
        assertNull(plugin.wayOf(block));
        assertEquals(1, player.getWorld().getEntitiesByClass(Item.class).size());
    }
}
