package com.leontab.compactor;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CompactorPluginTest {

    private PlayerMock player;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        CompactorPlugin plugin = MockBukkit.load(CompactorPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "compactor.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private int count(Material type) {
        int count = 0;
        for (ItemStack item : player.getInventory().getStorageContents()) {
            count += item != null && item.getType() == type ? item.getAmount() : 0;
        }
        return count;
    }

    @Test
    void makesBlocksAndKeepsTheRest() {
        player.getInventory().setItem(3, new ItemStack(Material.DIAMOND, 60));
        player.getInventory().setItem(7, new ItemStack(Material.DIAMOND, 10));
        player.performCommand("compact");
        assertEquals(7, count(Material.DIAMOND_BLOCK));
        assertEquals(7, count(Material.DIAMOND));
    }

    @Test
    void nuggetsBecomeBlocksRightAway() {
        player.getInventory().addItem(new ItemStack(Material.IRON_NUGGET, 18), new ItemStack(Material.IRON_INGOT, 7));
        player.performCommand("compact");
        assertEquals(1, count(Material.IRON_BLOCK));
        assertEquals(0, count(Material.IRON_INGOT));
        assertEquals(0, count(Material.IRON_NUGGET));
    }

    @Test
    void namedItemsStay() {
        ItemStack special = new ItemStack(Material.EMERALD, 20);
        ItemMeta meta = special.getItemMeta();
        meta.setDisplayName("Lucky");
        special.setItemMeta(meta);
        player.getInventory().addItem(special);
        player.performCommand("compact");
        assertEquals(20, count(Material.EMERALD));
        assertEquals(0, count(Material.EMERALD_BLOCK));
    }
}
