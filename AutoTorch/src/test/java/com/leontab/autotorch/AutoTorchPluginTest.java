package com.leontab.autotorch;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AutoTorchPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Block block;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(AutoTorchPlugin.class);
        player = server.addPlayer("Player");
        player.setGameMode(GameMode.SURVIVAL);
        block = player.getWorld().getBlockAt(5, 20, 5);
        block.getRelative(BlockFace.DOWN).setType(Material.STONE);
        player.setLocation(block.getLocation().add(0.5, 0, 0.5));
        player.getInventory().addItem(new ItemStack(Material.TORCH, 3));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void itIsOffAtFirst() {
        server.getScheduler().performTicks(40);
        assertEquals(Material.AIR, block.getType());
        player.performCommand("autotorch");
        assertEquals("§aThe automatic torch is on.", player.nextMessage());
        player.performCommand("autotorch");
        assertEquals("§eThe automatic torch is off.", player.nextMessage());
    }

    @Test
    void itPlacesTorchesAtNight() {
        player.getWorld().setTime(18_000);
        player.performCommand("autotorch");
        player.setSneaking(true);
        server.getScheduler().performTicks(40);
        assertEquals(Material.AIR, block.getType());
        player.setSneaking(false);
        server.getScheduler().performTicks(40);
        assertEquals(Material.TORCH, block.getType());
        assertTrue(player.getInventory().contains(Material.TORCH, 2));
        assertFalse(player.getInventory().contains(Material.TORCH, 3));
    }
}
