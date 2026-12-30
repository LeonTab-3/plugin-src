package com.leontab.beartrap;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BearTrapPluginTest {

    private ServerMock server;
    private BearTrapPlugin plugin;
    private PlayerMock player;
    private Block block;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BearTrapPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "beartrap.give", true);
        block = player.getWorld().getBlockAt(5, 10, 5);
        player.performCommand("beartrap");
        block.setType(Material.HEAVY_WEIGHTED_PRESSURE_PLATE);
        server.getPluginManager().callEvent(new BlockPlaceEvent(block, block.getState(), block,
                player.getInventory().getItem(0), player, true, EquipmentSlot.HAND));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void victimsCannotWalk() {
        PlayerMock victim = server.addPlayer("Victim");
        plugin.snap(block, player);
        assertEquals(Material.HEAVY_WEIGHTED_PRESSURE_PLATE, block.getType());
        plugin.snap(block, victim);
        assertEquals(Material.AIR, block.getType());
        assertEquals("§cYou stepped into a bear trap!", victim.nextMessage());
        Location to = victim.getLocation().add(1, 0, 0);
        PlayerMoveEvent event = new PlayerMoveEvent(victim, victim.getLocation(), to);
        server.getPluginManager().callEvent(event);
        assertEquals(victim.getLocation().getX(), event.getTo().getX());
    }

    @Test
    void theTrapComesBack() {
        BlockBreakEvent event = new BlockBreakEvent(block, player);
        server.getPluginManager().callEvent(event);
        assertFalse(event.isDropItems());
        assertEquals(1, player.getWorld().getEntitiesByClass(Item.class).size());
    }
}
