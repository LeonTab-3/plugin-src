package com.leontab.lagcleaner;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LagCleanerPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        LagCleanerPlugin plugin = MockBukkit.load(LagCleanerPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "lagcleaner.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Item drop(Material material, String name) {
        ItemStack stack = new ItemStack(material);
        if (name != null) {
            ItemMeta meta = stack.getItemMeta();
            meta.setDisplayName(name);
            stack.setItemMeta(meta);
        }
        return player.getWorld().dropItem(player.getLocation(), stack);
    }

    @Test
    void onlyRubbishIsRemoved() {
        Item dirt = drop(Material.DIRT, null);
        Item diamond = drop(Material.DIAMOND, null);
        Item sword = drop(Material.STONE_SWORD, "Bob's sword");
        player.performCommand("lagcleaner");
        assertEquals("§a1 piles of items were removed.", player.nextMessage());
        assertTrue(dirt.isDead());
        assertFalse(diamond.isDead());
        assertFalse(sword.isDead());
    }

    @Test
    void fewItemsStay() {
        Item dirt = drop(Material.DIRT, null);
        server.getScheduler().performTicks(18_000);
        assertNull(player.nextMessage());
        assertFalse(dirt.isDead());
    }
}
