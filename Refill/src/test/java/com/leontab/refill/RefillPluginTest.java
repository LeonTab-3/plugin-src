package com.leontab.refill;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerItemBreakEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RefillPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(RefillPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void useUp(ItemStack last) {
        player.getInventory().setItemInMainHand(last);
        Block block = player.getWorld().getBlockAt(1, 60, 1);
        server.getPluginManager().callEvent(new BlockPlaceEvent(block, block.getState(), block, last, player, true,
                EquipmentSlot.HAND));
        player.getInventory().setItemInMainHand(null);
        server.getScheduler().performOneTick();
    }

    @Test
    void takesTheNextStack() {
        player.getInventory().setItem(20, new ItemStack(Material.DIRT, 5));
        useUp(new ItemStack(Material.DIRT));
        assertEquals(new ItemStack(Material.DIRT, 5), player.getInventory().getItemInMainHand());
        assertNull(player.getInventory().getItem(20));
    }

    @Test
    void doesNotTakeOtherItemsOrTheHotbar() {
        player.getInventory().setItem(20, new ItemStack(Material.STONE, 5));
        player.getInventory().setItem(3, new ItemStack(Material.DIRT, 5));
        useUp(new ItemStack(Material.DIRT));
        assertTrue(player.getInventory().getItemInMainHand().getType().isAir());
    }

    @Test
    void replacesBrokenTools() {
        ItemStack broken = new ItemStack(Material.IRON_PICKAXE);
        player.getInventory().setItemInMainHand(broken);
        player.getInventory().setItem(20, new ItemStack(Material.IRON_PICKAXE));
        server.getPluginManager().callEvent(new PlayerItemBreakEvent(player, broken));
        player.getInventory().setItemInMainHand(null);
        server.getScheduler().performOneTick();
        assertEquals(Material.IRON_PICKAXE, player.getInventory().getItemInMainHand().getType());
    }

    @Test
    void canBeTurnedOff() {
        player.getInventory().setItem(20, new ItemStack(Material.DIRT, 5));
        assertTrue(player.performCommand("refill"));
        useUp(new ItemStack(Material.DIRT));
        assertTrue(player.getInventory().getItemInMainHand().getType().isAir());
    }
}
