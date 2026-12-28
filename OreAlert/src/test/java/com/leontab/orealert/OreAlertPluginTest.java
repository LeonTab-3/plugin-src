package com.leontab.orealert;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class OreAlertPluginTest {

    private ServerMock server;
    private OreAlertPlugin plugin;
    private PlayerMock staff;
    private PlayerMock miner;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(OreAlertPlugin.class);
        staff = server.addPlayer("Staff");
        staff.setOp(true);
        miner = server.addPlayer("Miner");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Block ore(int x) {
        Block block = miner.getWorld().getBlockAt(x, 12, 0);
        block.setType(Material.DIAMOND_ORE);
        return block;
    }

    private void mine(int x) {
        server.getPluginManager().callEvent(new BlockBreakEvent(ore(x), miner));
    }

    private boolean isAlerted() {
        String message;
        while ((message = staff.nextMessage()) != null) {
            if (message.contains("[OreAlert]")) {
                return true;
            }
        }
        return false;
    }

    @Test
    void manyVeinsCauseOneMessage() {
        for (int i = 0; i < 5; i++) {
            mine(i * 20);
        }
        assertFalse(isAlerted());
        mine(100);
        assertTrue(isAlerted());
        mine(120);
        assertFalse(isAlerted());
    }

    @Test
    void oneBigVeinIsFine() {
        for (int i = 0; i < 7; i++) {
            mine(i);
        }
        assertFalse(isAlerted());
    }

    @Test
    void oldVeinsDoNotCount() {
        for (int i = 0; i < 5; i++) {
            mine(i * 20);
        }
        plugin.clock = Clock.offset(Clock.systemUTC(), Duration.ofMinutes(11));
        mine(100);
        assertFalse(isAlerted());
    }

    @Test
    void placedOresDoNotCount() {
        for (int i = 0; i < 10; i++) {
            Block block = ore(i * 20);
            server.getPluginManager().callEvent(new BlockPlaceEvent(block, block.getState(),
                    block.getRelative(BlockFace.DOWN), new ItemStack(Material.DIAMOND_ORE), miner, true,
                    EquipmentSlot.HAND));
            mine(i * 20);
        }
        assertFalse(isAlerted());
    }
}
