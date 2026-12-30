package com.leontab.autocrafter;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AutoCrafterPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(AutoCrafterPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void thePatternStays() {
        ItemStack[] items = new ItemStack[9];
        assertFalse(AutoCrafterPlugin.isFilled(items));
        items[0] = new ItemStack(Material.OAK_PLANKS, 5);
        items[3] = new ItemStack(Material.OAK_PLANKS, 2);
        assertTrue(AutoCrafterPlugin.isFilled(items));
        items[3].setAmount(1);
        assertFalse(AutoCrafterPlugin.isFilled(items));
        assertNull(player.nextMessage());
    }
}
