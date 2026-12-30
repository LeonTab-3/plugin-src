package com.leontab.communitychest;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

class CommunityChestPluginTest {

    private ServerMock server;
    private CommunityChestPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(CommunityChestPlugin.class);
        player = server.addPlayer("Player");
        friend = server.addPlayer("Friend");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void everybodySeesTheSameItems() {
        player.performCommand("communitychest");
        player.getOpenInventory().getTopInventory().setItem(5, new ItemStack(Material.GOLD_INGOT, 9));
        friend.performCommand("communitychest");
        assertEquals(9, friend.getOpenInventory().getTopInventory().getItem(5).getAmount());
    }

    @Test
    void theItemsAreSaved() {
        player.performCommand("communitychest");
        player.getOpenInventory().getTopInventory().setItem(53, new ItemStack(Material.GOLD_INGOT, 9));
        player.closeInventory();
        YamlConfiguration saved = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "chest.yml"));
        assertEquals(new ItemStack(Material.GOLD_INGOT, 9), saved.getList("items").get(53));
    }
}
