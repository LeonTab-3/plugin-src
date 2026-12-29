package com.leontab.soulbound;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SoulboundPluginTest {

    private ServerMock server;
    private SoulboundPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SoulboundPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void bind(Material type) {
        player.getInventory().setItemInMainHand(new ItemStack(type));
        player.performCommand("bind");
    }

    /** Returns what drops. */
    private List<ItemStack> die() {
        List<ItemStack> drops = new ArrayList<>();
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null) {
                drops.add(item);
            }
        }
        PlayerDeathEvent event = new PlayerDeathEvent(player, drops, 0, "died");
        server.getPluginManager().callEvent(event);
        if (!event.getKeepInventory()) {
            player.getInventory().clear(); // Like the real server
        }
        return event.getDrops();
    }

    @Test
    void boundItemsStayAndOthersDrop() {
        player.getInventory().setItem(20, plugin.createStone());
        bind(Material.DIAMOND_SWORD);
        assertTrue(plugin.isBound(player.getInventory().getItemInMainHand()));
        assertNull(player.getInventory().getItem(20));
        player.getInventory().setItem(10, new ItemStack(Material.DIRT, 5));
        player.getInventory().setHelmet(new ItemStack(Material.IRON_HELMET));

        List<ItemStack> drops = die();
        assertEquals(2, drops.size());
        assertTrue(drops.stream().noneMatch(plugin::isBound));
        assertTrue(plugin.isBound(player.getInventory().getItemInMainHand()));
        assertFalse(player.getInventory().contains(Material.DIRT));
        assertNull(player.getInventory().getHelmet());
    }

    @Test
    void everythingDropsWithoutBoundItems() {
        player.getInventory().setItem(10, new ItemStack(Material.DIRT, 5));
        assertEquals(1, die().size());
        assertFalse(player.getInventory().contains(Material.DIRT));
    }

    @Test
    void bindingNeedsAStone() {
        bind(Material.DIAMOND_SWORD);
        assertFalse(plugin.isBound(player.getInventory().getItemInMainHand()));
        // A normal ender eye is no soul stone
        player.getInventory().setItem(20, new ItemStack(Material.ENDER_EYE));
        bind(Material.DIAMOND_SWORD);
        assertFalse(plugin.isBound(player.getInventory().getItemInMainHand()));
    }

    @Test
    void onlyToolsCanBeBound() {
        player.getInventory().setItem(20, plugin.createStone());
        bind(Material.DIAMOND);
        assertFalse(plugin.isBound(player.getInventory().getItemInMainHand()));
        assertNotNull(player.getInventory().getItem(20));
    }

    @Test
    void nothingIsLostWhenAnotherPluginStopsTheDeath() {
        player.getInventory().setItem(20, plugin.createStone());
        bind(Material.DIAMOND_SWORD);
        player.getInventory().setItem(10, new ItemStack(Material.DIRT, 5));
        PlayerDeathEvent event = new PlayerDeathEvent(player, new ArrayList<>(), 0, "died");
        event.setCancelled(true);
        server.getPluginManager().callEvent(event);
        assertTrue(player.getInventory().contains(Material.DIRT));
    }
}
