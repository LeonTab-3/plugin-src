package com.leontab.bonemealplus;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoneMealPlusPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Block block;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(BoneMealPlusPlugin.class);
        player = server.addPlayer("Player");
        block = player.getWorld().getBlockAt(5, 20, 5);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void sugarCaneGrowsToThree() {
        block.setType(Material.SUGAR_CANE);
        assertTrue(BoneMealPlusPlugin.grow(block));
        assertTrue(BoneMealPlusPlugin.grow(block.getRelative(BlockFace.UP)));
        assertEquals(Material.SUGAR_CANE, block.getRelative(0, 2, 0).getType());
        assertFalse(BoneMealPlusPlugin.grow(block));
    }

    @Test
    void theBoneMealIsUsedUp() {
        block.setType(Material.CACTUS);
        ItemStack meal = new ItemStack(Material.BONE_MEAL, 5);
        for (int i = 0; i < 4; i++) {
            server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, meal, block,
                    BlockFace.UP, EquipmentSlot.HAND));
        }
        assertEquals(3, meal.getAmount());
    }

    @Test
    void stoneDoesNotGrow() {
        block.setType(Material.STONE);
        assertFalse(BoneMealPlusPlugin.grow(block));
    }
}
