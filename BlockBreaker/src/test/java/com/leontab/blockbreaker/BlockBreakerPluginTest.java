package com.leontab.blockbreaker;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlockBreakerPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(BlockBreakerPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void toolsWearOut() {
        ItemStack pickaxe = new ItemStack(Material.WOODEN_PICKAXE);
        int uses = 0;
        while (pickaxe != null) {
            pickaxe = BlockBreakerPlugin.use(pickaxe);
            uses++;
        }
        assertEquals(Material.WOODEN_PICKAXE.getMaxDurability(), uses);
    }

    @Test
    void onlyToolsCount() {
        assertTrue(BlockBreakerPlugin.isTool(Material.IRON_AXE));
        assertFalse(BlockBreakerPlugin.isTool(Material.IRON_SWORD));
        assertFalse(BlockBreakerPlugin.isTool(Material.ARROW));
    }
}
