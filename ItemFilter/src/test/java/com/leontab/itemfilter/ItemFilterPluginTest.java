package com.leontab.itemfilter;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ItemFilterPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ItemFilterPlugin.class);
        player = server.addPlayer("Player");
        player.getInventory().setItemInMainHand(new ItemStack(Material.COBBLESTONE));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean picksUp(ItemStack stack) {
        Item item = player.getWorld().dropItem(player.getLocation(), stack);
        EntityPickupItemEvent event = new EntityPickupItemEvent(player, item, 0);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void filteredItemsStayOnTheGround() {
        assertTrue(picksUp(new ItemStack(Material.COBBLESTONE)));
        player.performCommand("filter");
        assertFalse(picksUp(new ItemStack(Material.COBBLESTONE)));
        assertTrue(picksUp(new ItemStack(Material.DIAMOND)));
        player.performCommand("filter");
        assertTrue(picksUp(new ItemStack(Material.COBBLESTONE)));
    }

    @Test
    void specialItemsAreNeverFiltered() {
        player.performCommand("filter");
        ItemStack special = new ItemStack(Material.COBBLESTONE);
        ItemMeta meta = special.getItemMeta();
        meta.setDisplayName("My first stone");
        special.setItemMeta(meta);
        assertTrue(picksUp(special));
    }

    @Test
    void clearingWorks() {
        player.performCommand("filter");
        player.performCommand("filter clear");
        assertTrue(picksUp(new ItemStack(Material.COBBLESTONE)));
    }
}
