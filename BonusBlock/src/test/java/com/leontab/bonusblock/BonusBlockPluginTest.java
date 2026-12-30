package com.leontab.bonusblock;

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

class BonusBlockPluginTest {

    private ServerMock server;
    private BonusBlockPlugin plugin;
    private PlayerMock player;
    private Block block;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BonusBlockPlugin.class);
        player = server.addPlayer("Player");
        plugin.getConfig().set("chance", 100);
        plugin.choose(Material.SAND);
        block = player.getWorld().getBlockAt(2, 5, 2);
        block.setType(Material.SAND);
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void dig() {
        server.getPluginManager().callEvent(new BlockBreakEvent(block, player));
    }

    @Test
    void theRightBlockHasADiamond() {
        dig();
        assertEquals("§bA diamond was inside!", player.nextMessage());
        block.setType(Material.GRAVEL);
        dig();
        assertNull(player.nextMessage());
    }

    @Test
    void ownBlocksDoNotCount() {
        server.getPluginManager().callEvent(new BlockPlaceEvent(block, block.getState(), block, new ItemStack(
                Material.SAND), player, true, EquipmentSlot.HAND));
        dig();
        assertNull(player.nextMessage());
    }
}
