package com.leontab.safeitems;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Item;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SafeItemsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(SafeItemsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean isProtected(ItemStack item) {
        Item dropped = player.getWorld().dropItem(player.getLocation(), item);
        server.getPluginManager().callEvent(new ItemSpawnEvent(dropped));
        return dropped.isInvulnerable();
    }

    @Test
    void onlyTreasuresAreSafe() {
        assertTrue(isProtected(new ItemStack(Material.DIAMOND_PICKAXE)));
        assertTrue(isProtected(new ItemStack(Material.RED_SHULKER_BOX)));
        assertFalse(isProtected(new ItemStack(Material.DIRT)));
        ItemStack sword = new ItemStack(Material.IRON_SWORD);
        assertFalse(isProtected(sword));
        sword.addUnsafeEnchantment(Enchantment.DAMAGE_ALL, 1);
        assertTrue(isProtected(sword));
    }

    @Test
    void starsWork() {
        assertTrue(SafeItemsPlugin.fits("DIAMOND*", "DIAMOND"));
        assertFalse(SafeItemsPlugin.fits("DIAMOND", "DIAMOND_ORE"));
        assertTrue(SafeItemsPlugin.fits("*_ORE", "DIAMOND_ORE"));
    }
}
