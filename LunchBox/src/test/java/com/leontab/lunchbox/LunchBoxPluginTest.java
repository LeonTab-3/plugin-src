package com.leontab.lunchbox;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LunchBoxPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        LunchBoxPlugin plugin = MockBukkit.load(LunchBoxPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "lunchbox.give", true);
        player.performCommand("lunchbox");
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItemInMainHand(), null, BlockFace.SELF, EquipmentSlot.HAND));
        player.getOpenInventory().getTopInventory().addItem(new ItemStack(Material.BREAD, 3),
                new ItemStack(Material.DIRT, 2));
        player.closeInventory();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private int hungry(int level) {
        player.setFoodLevel(level);
        server.getPluginManager().callEvent(new FoodLevelChangeEvent(player, level));
        server.getScheduler().performOneTick();
        return player.getFoodLevel();
    }

    @Test
    void itFeedsYou() {
        assertTrue(player.getInventory().contains(Material.DIRT));
        assertFalse(player.getInventory().contains(Material.BREAD));
        assertEquals(17, hungry(17)); // Bread would be wasted
        assertEquals(20, hungry(15));
        assertEquals(19, hungry(14));
        assertEquals(15, hungry(10));
        assertEquals(10, hungry(10)); // Empty
    }

    @Test
    void theOtherHandCounts() {
        ItemStack box = player.getInventory().getItemInMainHand();
        player.getInventory().setItemInMainHand(null);
        player.getInventory().setItemInOffHand(box);
        assertEquals(20, hungry(15));
    }
}
