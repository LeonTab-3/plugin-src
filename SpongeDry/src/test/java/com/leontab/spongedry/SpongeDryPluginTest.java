package com.leontab.spongedry;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpongeDryPluginTest {

    private ServerMock server;
    private SpongeDryPlugin plugin;
    private PlayerMock player;
    private Block block;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SpongeDryPlugin.class);
        player = server.addPlayer("Player");
        block = player.getWorld().getBlockAt(5, 20, 5);
        player.getWorld().loadChunk(0, 0);
        block.setType(Material.WET_SPONGE);
        server.getPluginManager().callEvent(new BlockPlaceEvent(block, block.getState(), block,
                new ItemStack(Material.WET_SPONGE), player, true, EquipmentSlot.HAND));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void aCampfireIsFaster() {
        block.getRelative(BlockFace.DOWN).setType(Material.CAMPFIRE);
        server.getScheduler().performTicks(9 * 20);
        assertEquals(Material.WET_SPONGE, block.getType());
        server.getScheduler().performTicks(20);
        assertEquals(Material.SPONGE, block.getType());
    }

    @Test
    void theNightDoesNotDry() {
        player.getWorld().setTime(15_000);
        assertEquals(0, plugin.secondsFor(block));
        player.getWorld().setTime(5000);
        assertEquals(60, plugin.secondsFor(block));
    }
}
