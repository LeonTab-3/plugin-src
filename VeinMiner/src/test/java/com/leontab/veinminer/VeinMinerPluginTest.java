package com.leontab.veinminer;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VeinMinerPluginTest {

    private PlayerMock player;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        MockBukkit.load(VeinMinerPlugin.class);
        player = server.addPlayer("Player");
        player.setGameMode(GameMode.SURVIVAL);
        player.getInventory().setItemInMainHand(new ItemStack(Material.IRON_PICKAXE));
        player.setSneaking(true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Block block(int x) {
        return player.getWorld().getBlockAt(x, 50, 0);
    }

    private void placeVein(Material... materials) {
        for (int i = 0; i < materials.length; i++) {
            block(i).setType(materials[i]);
        }
    }

    @Test
    void wholeVeinBreaks() {
        placeVein(Material.IRON_ORE, Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE, Material.GOLD_ORE);
        player.simulateBlockBreak(block(0));
        assertTrue(block(1).getType().isAir());
        assertTrue(block(2).getType().isAir());
        assertEquals(Material.GOLD_ORE, block(3).getType());
    }

    @Test
    void onlyWhileSneaking() {
        placeVein(Material.IRON_ORE, Material.IRON_ORE);
        player.setSneaking(false);
        player.simulateBlockBreak(block(0));
        assertEquals(Material.IRON_ORE, block(1).getType());
    }

    @Test
    void toolHasToFit() {
        placeVein(Material.OAK_LOG, Material.OAK_LOG, Material.OAK_LOG);
        player.simulateBlockBreak(block(0));
        assertEquals(Material.OAK_LOG, block(1).getType());
        player.getInventory().setItemInMainHand(new ItemStack(Material.IRON_AXE));
        player.simulateBlockBreak(block(1));
        assertTrue(block(2).getType().isAir());
    }

    @Test
    void numberOfBlocksIsLimited() {
        for (int i = 0; i < 100; i++) {
            block(i).setType(Material.COAL_ORE);
        }
        player.simulateBlockBreak(block(0));
        assertTrue(block(63).getType().isAir());
        assertEquals(Material.COAL_ORE, block(64).getType());
    }
}
