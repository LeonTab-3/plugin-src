package com.leontab.backpack;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

class BackpackPluginTest {

    private ServerMock server;
    private BackpackPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock(new ItemLoadingServer());
        plugin = MockBukkit.load(BackpackPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Inventory open(PlayerMock player) {
        player.performCommand("backpack");
        return player.getOpenInventory().getTopInventory();
    }

    @Test
    void itemsStayInTheirSlot() {
        open(player).setItem(5, new ItemStack(Material.DIAMOND, 3));
        player.closeInventory();
        assertEquals(new ItemStack(Material.DIAMOND, 3), open(player).getItem(5));
    }

    @Test
    void openingItTwiceKeepsTheItems() {
        open(player).setItem(0, new ItemStack(Material.DIAMOND));
        assertEquals(new ItemStack(Material.DIAMOND), open(player).getItem(0));
    }

    @Test
    void everyPlayerHasTheirOwn() {
        open(player).setItem(0, new ItemStack(Material.DIAMOND));
        player.closeInventory();
        assertTrue(open(server.addPlayer("Other")).isEmpty());
    }

    @Test
    void openBackpackIsSavedWhenTheServerStops() {
        open(player).setItem(0, new ItemStack(Material.DIAMOND));
        server.getPluginManager().disablePlugin(plugin);
        server.getPluginManager().enablePlugin(plugin);
        assertTrue(open(player).contains(Material.DIAMOND));
    }

    @Test
    void brokenFileIsNotOverwritten() throws IOException {
        File file = new File(plugin.getDataFolder(), "backpacks/" + player.getUniqueId() + ".yml");
        Files.createDirectories(file.getParentFile().toPath());
        Files.writeString(file.toPath(), "0: [broken");
        player.performCommand("backpack");
        player.closeInventory();
        assertEquals("0: [broken", Files.readString(file.toPath()));
    }
}
