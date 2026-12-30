package com.leontab.itemban;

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

class ItemBanPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        ItemBanPlugin plugin = MockBukkit.load(ItemBanPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "itemban.manage", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean canPlace(Material type) {
        Block block = player.getWorld().getBlockAt(0, 10, 0);
        BlockPlaceEvent event = new BlockPlaceEvent(block, block.getState(), block, new ItemStack(type), player, true,
                EquipmentSlot.HAND);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void forbiddenItemsCannotBeUsed() {
        assertTrue(canPlace(Material.TNT));
        player.performCommand("itemban add tnt");
        assertFalse(canPlace(Material.TNT));
        assertTrue(canPlace(Material.STONE));
        player.performCommand("itemban remove TNT");
        assertTrue(canPlace(Material.TNT));
    }

    @Test
    void theItemInTheHandIsTheDefault() {
        player.getInventory().setItemInMainHand(new ItemStack(Material.LAVA_BUCKET));
        player.performCommand("itemban add");
        player.performCommand("itemban list");
        assertEquals("§alava_bucket is forbidden now.", player.nextMessage());
        assertEquals("§eForbidden: lava_bucket", player.nextMessage());
    }
}
