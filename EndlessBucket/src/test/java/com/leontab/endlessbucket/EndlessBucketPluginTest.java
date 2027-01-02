package com.leontab.endlessbucket;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EndlessBucketPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        EndlessBucketPlugin plugin = MockBukkit.load(EndlessBucketPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "endlessbucket.give", true);
        player.performCommand("endlessbucket");
        player.getInventory().setHeldItemSlot(0);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private ItemStack empty() {
        Block block = player.getWorld().getBlockAt(0, 10, 0);
        PlayerBucketEmptyEvent event = new PlayerBucketEmptyEvent(player, block, block, BlockFace.UP,
                Material.WATER_BUCKET, new ItemStack(Material.BUCKET), EquipmentSlot.HAND);
        server.getPluginManager().callEvent(event);
        return event.getItemStack();
    }

    @Test
    void itStaysFull() {
        assertEquals(player.getInventory().getItem(0), empty());
        player.getInventory().setItem(0, new ItemStack(Material.WATER_BUCKET));
        assertEquals(Material.BUCKET, empty().getType());
    }

    @Test
    void animalsDoNotSwallowIt() {
        Entity axolotl = player.getWorld().spawnEntity(player.getLocation(), EntityType.AXOLOTL);
        PlayerInteractEntityEvent event = new PlayerInteractEntityEvent(player, axolotl, EquipmentSlot.HAND);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
        player.getInventory().setItem(0, new ItemStack(Material.WATER_BUCKET));
        PlayerInteractEntityEvent usual = new PlayerInteractEntityEvent(player, axolotl, EquipmentSlot.HAND);
        server.getPluginManager().callEvent(usual);
        assertFalse(usual.isCancelled());
    }
}
