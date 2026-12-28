package com.leontab.recycler;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RecyclerPluginTest {

    private PlayerMock player;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        MockBukkit.load(RecyclerPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void recycle(ItemStack item) {
        player.getInventory().setItemInMainHand(item);
        player.performCommand("recycle");
    }

    @Test
    void newItemsGiveHalf() {
        recycle(new ItemStack(Material.DIAMOND_CHESTPLATE));
        assertTrue(player.getInventory().contains(Material.DIAMOND, 4));
        assertFalse(player.getInventory().contains(Material.DIAMOND_CHESTPLATE));
    }

    @Test
    void usedItemsGiveLess() {
        ItemStack chestplate = new ItemStack(Material.IRON_CHESTPLATE);
        Damageable meta = (Damageable) chestplate.getItemMeta();
        meta.setDamage(chestplate.getType().getMaxDurability() / 2 - 1);
        chestplate.setItemMeta(meta);
        recycle(chestplate);
        assertTrue(player.getInventory().contains(Material.IRON_INGOT, 2));
    }

    @Test
    void specialAndWorthlessItemsStay() {
        ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
        sword.addUnsafeEnchantment(Enchantment.MENDING, 1);
        recycle(sword);
        assertTrue(player.getInventory().contains(Material.DIAMOND_SWORD));
        recycle(new ItemStack(Material.IRON_SHOVEL));
        assertTrue(player.getInventory().contains(Material.IRON_SHOVEL));
        recycle(new ItemStack(Material.DIAMOND_BLOCK));
        assertTrue(player.getInventory().contains(Material.DIAMOND_BLOCK));
        assertFalse(player.getInventory().contains(Material.DIAMOND));
    }
}
