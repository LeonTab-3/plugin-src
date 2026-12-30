package com.leontab.autotool;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AutoToolPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(AutoToolPlugin.class);
        player = server.addPlayer("Player");
        player.getInventory().setItem(2, new ItemStack(Material.STONE_PICKAXE));
        player.getInventory().setItem(4, new ItemStack(Material.DIAMOND_PICKAXE));
        player.getInventory().setItem(5, new ItemStack(Material.IRON_AXE));
        player.getInventory().setHeldItemSlot(0);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theBestToolIsFound() {
        assertEquals(4, AutoToolPlugin.findBest(player, Material.STONE));
        assertEquals(5, AutoToolPlugin.findBest(player, Material.OAK_LOG));
        assertEquals(-1, AutoToolPlugin.findBest(player, Material.DIRT));
    }

    @Test
    void itIsOffUntilThePlayerWantsIt() {
        Block block = player.getWorld().getBlockAt(0, 20, 0);
        block.setType(Material.STONE);
        for (int expected : new int[]{0, 4}) {
            server.getPluginManager().callEvent(new BlockDamageEvent(player, block, new ItemStack(Material.AIR),
                    false));
            assertEquals(expected, player.getInventory().getHeldItemSlot());
            player.performCommand("autotool");
        }
    }
}
