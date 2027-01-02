package com.leontab.itemfinder;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ItemFinderPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        ItemFinderPlugin plugin = MockBukkit.load(ItemFinderPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "itemfinder.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void enderChestsCountToo() {
        PlayerMock rich = server.addPlayer("Rich");
        player.getInventory().addItem(new ItemStack(Material.EMERALD, 3));
        rich.getInventory().addItem(new ItemStack(Material.EMERALD, 60));
        rich.getEnderChest().addItem(new ItemStack(Material.EMERALD, 5));
        player.performCommand("finditem emerald");
        assertEquals("§6Who has emerald:", player.nextMessage());
        assertEquals("§eRich: 65 (5 in the ender chest)", player.nextMessage());
        assertEquals("§ePlayer: 3", player.nextMessage());
        player.performCommand("finditem dragon_egg");
        assertEquals("§6Nobody has dragon egg.", player.nextMessage());
        player.performCommand("finditem nonsense");
        assertEquals("§cThere is no item called nonsense.", player.nextMessage());
    }

    @Test
    void stacksAreCountedTogether() {
        ItemStack[] items = {new ItemStack(Material.DIRT, 64), null, new ItemStack(Material.STONE, 3),
                new ItemStack(Material.DIRT, 2)};
        assertEquals(66, ItemFinderPlugin.count(items, Material.DIRT));
        assertEquals(0, ItemFinderPlugin.count(items, Material.DIAMOND));
    }
}
