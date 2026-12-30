package com.leontab.chunkloader;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChunkLoaderPluginTest {

    private ServerMock server;
    private ChunkLoaderPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ChunkLoaderPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "chunkloader.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theCommandGivesTheBlock() {
        player.performCommand("chunkloader");
        assertEquals(Material.LODESTONE, player.getInventory().getItem(0).getType());
        assertEquals(0, plugin.countOf(player));
    }

    @Test
    void normalLodestonesDoNothing() {
        Block block = player.getWorld().getBlockAt(5, 20, 5);
        block.setType(Material.LODESTONE);
        server.getPluginManager().callEvent(new BlockPlaceEvent(block, block.getState(), block,
                new ItemStack(Material.LODESTONE), player, true, EquipmentSlot.HAND));
        assertEquals(0, plugin.countOf(player));
        assertNull(player.nextMessage());
    }
}
