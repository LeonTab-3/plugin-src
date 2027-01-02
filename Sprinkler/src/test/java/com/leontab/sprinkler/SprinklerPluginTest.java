package com.leontab.sprinkler;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SprinklerPluginTest {

    private ServerMock server;
    private SprinklerPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SprinklerPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "sprinkler.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void itIsRememberedAndComesBack() {
        player.performCommand("sprinkler");
        Block block = player.getWorld().getBlockAt(5, 10, 5);
        block.setType(Material.LIGHTNING_ROD);
        assertFalse(plugin.isSprinkler(block));
        server.getPluginManager().callEvent(new BlockPlaceEvent(block, block.getState(), block,
                player.getInventory().getItem(0), player, true, EquipmentSlot.HAND));
        assertTrue(plugin.isSprinkler(block));
        BlockBreakEvent event = new BlockBreakEvent(block, player);
        server.getPluginManager().callEvent(event);
        assertFalse(event.isDropItems());
        assertFalse(plugin.isSprinkler(block));
    }

    @Test
    void usualRodsAreNoSprinklers() {
        Block block = player.getWorld().getBlockAt(5, 10, 5);
        block.setType(Material.LIGHTNING_ROD);
        server.getPluginManager().callEvent(new BlockPlaceEvent(block, block.getState(), block,
                new ItemStack(Material.LIGHTNING_ROD), player, true, EquipmentSlot.HAND));
        assertFalse(plugin.isSprinkler(block));
        BlockBreakEvent event = new BlockBreakEvent(block, player);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isDropItems());
    }
}
