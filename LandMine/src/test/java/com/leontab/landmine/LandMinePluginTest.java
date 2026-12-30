package com.leontab.landmine;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LandMinePluginTest {

    private ServerMock server;
    private LandMinePlugin plugin;
    private PlayerMock player;
    private Block block;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LandMinePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "landmine.give", true);
        block = player.getWorld().getBlockAt(5, 10, 5);
        player.performCommand("landmine");
        block.setType(Material.STONE_PRESSURE_PLATE);
        server.getPluginManager().callEvent(new BlockPlaceEvent(block, block.getState(), block,
                player.getInventory().getItem(0), player, true, EquipmentSlot.HAND));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theOwnerIsSafe() {
        assertFalse(plugin.isDangerous(block, player));
        assertTrue(plugin.isDangerous(block, server.addPlayer()));
        assertFalse(plugin.isDangerous(player.getWorld().getBlockAt(6, 10, 5), server.addPlayer()));
    }

    @Test
    void theOwnerGetsItBack() {
        BlockBreakEvent event = new BlockBreakEvent(block, player);
        server.getPluginManager().callEvent(event);
        assertFalse(event.isDropItems());
        assertFalse(plugin.isDangerous(block, server.addPlayer()));
        assertEquals(1, player.getWorld().getEntitiesByClass(Item.class).size());
    }
}
