package com.leontab.collections;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CollectionsPluginTest {

    private ServerMock server;
    private CollectionsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(CollectionsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void everyStepIsPaidOnce() {
        plugin.add(player, new ItemStack(Material.COAL, 49));
        assertNull(player.nextMessage());
        plugin.add(player, new ItemStack(Material.COAL, 1));
        assertEquals("§6Collection coal: step 1! You get 1 diamonds.", player.nextMessage());
        plugin.add(player, new ItemStack(Material.COAL, 64));
        assertNull(player.nextMessage());
        plugin.add(player, new ItemStack(Material.DIRT, 64));
        assertEquals(114, plugin.amountOf(player, Material.COAL));
        assertTrue(player.getInventory().contains(Material.DIAMOND, 1));
    }

    @Test
    void theMenuShowsEverything() {
        plugin.add(player, new ItemStack(Material.COAL, 10));
        player.performCommand("collections");
        ItemStack coal = player.getOpenInventory().getTopInventory().getItem(1);
        assertEquals("§7Collected: 10", coal.getItemMeta().getLore().get(0));
        assertEquals("§eNext at 50", coal.getItemMeta().getLore().get(2));
    }
}
