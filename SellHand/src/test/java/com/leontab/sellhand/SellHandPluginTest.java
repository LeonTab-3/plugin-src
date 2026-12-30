package com.leontab.sellhand;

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

class SellHandPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(SellHandPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theRestStays() {
        player.getInventory().addItem(new ItemStack(Material.COAL, 64), new ItemStack(Material.COAL, 40));
        player.performCommand("worth");
        assertEquals("§eYou get 1 diamond for 64 pieces.", player.nextMessage());
        player.performCommand("sell hand");
        assertEquals("§aSold! You got 1 diamonds.", player.nextMessage());
        assertTrue(player.getInventory().containsAtLeast(new ItemStack(Material.COAL), 40));
        assertFalse(player.getInventory().containsAtLeast(new ItemStack(Material.COAL), 41));
        player.performCommand("sell all");
        assertEquals("§cThere is nothing to sell, or you need more of it.", player.nextMessage());
    }

    @Test
    void specialItemsStay() {
        ItemStack pearl = new ItemStack(Material.ENDER_PEARL, 16);
        ItemMeta meta = pearl.getItemMeta();
        meta.setDisplayName("Luna");
        pearl.setItemMeta(meta);
        player.getInventory().addItem(pearl, new ItemStack(Material.EMERALD, 6), new ItemStack(Material.DIRT, 64));
        player.performCommand("sell all");
        assertEquals("§aSold! You got 3 diamonds.", player.nextMessage());
        assertTrue(player.getInventory().contains(Material.ENDER_PEARL));
    }
}
