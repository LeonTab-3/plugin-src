package com.leontab.randomdrops;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RandomDropsPluginTest {

    private ServerMock server;
    private RandomDropsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(RandomDropsPlugin.class);
        player = server.addPlayer("Player");
        player.setOp(true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Material mine(Material type, Material drop) {
        Block block = player.getWorld().getBlockAt(0, 50, 0);
        block.setType(type);
        Item item = player.getWorld().dropItem(block.getLocation(), new ItemStack(drop));
        server.getPluginManager().callEvent(
                new BlockDropItemEvent(block, block.getState(), player, new ArrayList<>(List.of(item))));
        return item.getItemStack().getType();
    }

    @Test
    void theChallengeIsOffAtFirst() {
        assertEquals(Material.DIRT, mine(Material.DIRT, Material.DIRT));
    }

    @Test
    void theSameBlockAlwaysDropsTheSame() {
        player.performCommand("randomdrops on");
        Material first = mine(Material.DIRT, Material.DIRT);
        assertEquals(plugin.dropFor(Material.DIRT), first);
        assertEquals(first, mine(Material.DIRT, Material.DIRT));
        player.performCommand("randomdrops off");
        assertEquals(Material.DIRT, mine(Material.DIRT, Material.DIRT));
    }

    @Test
    void chestsKeepTheirContent() {
        player.performCommand("randomdrops on");
        assertEquals(Material.DIAMOND, mine(Material.CHEST, Material.DIAMOND));
    }

    @Test
    void creativeItemsNeverDrop() {
        for (int i = 0; i < 5; i++) {
            for (Material material : Material.values()) {
                Material drop = plugin.dropFor(material);
                if (drop != null) {
                    assertNotEquals(Material.BEDROCK, drop);
                    assertNotEquals(Material.ELYTRA, drop);
                    assertFalse(drop.name().endsWith("_SPAWN_EGG"));
                }
            }
            player.performCommand("randomdrops shuffle");
        }
    }
}
