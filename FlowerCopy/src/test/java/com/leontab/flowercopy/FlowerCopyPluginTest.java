package com.leontab.flowercopy;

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

class FlowerCopyPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Block flower;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(FlowerCopyPlugin.class);
        player = server.addPlayer("Player");
        flower = player.getWorld().getBlockAt(8, 5, 8);
        flower.setType(Material.ALLIUM);
        player.getInventory().setItemInMainHand(new ItemStack(Material.BONE_MEAL, 2));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private int click() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
                player.getInventory().getItemInMainHand(), flower, BlockFace.UP, EquipmentSlot.HAND));
        int flowers = 0;
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                flowers += flower.getRelative(x, 0, z).getType() == Material.ALLIUM ? 1 : 0;
            }
        }
        return flowers;
    }

    @Test
    void theSameFlowerSpreads() {
        int flowers = click();
        assertTrue(flowers >= 2 && flowers <= 4, "" + flowers);
        assertEquals(1, player.getInventory().getItemInMainHand().getAmount());
    }

    @Test
    void withoutGroundNothingGrows() {
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                flower.getRelative(x, -1, z).setType(Material.STONE);
            }
        }
        assertEquals(1, click());
        assertEquals(2, player.getInventory().getItemInMainHand().getAmount());
    }
}
