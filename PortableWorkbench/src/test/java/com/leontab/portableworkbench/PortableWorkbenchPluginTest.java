package com.leontab.portableworkbench;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PortableWorkbenchPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        PortableWorkbenchPlugin plugin = MockBukkit.load(PortableWorkbenchPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "portableworkbench.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void itIsNotANormalWorkbench() {
        player.performCommand("portableworkbench");
        ItemStack bench = player.getInventory().getItem(0);
        assertEquals(Material.CRAFTING_TABLE, bench.getType());
        assertFalse(bench.isSimilar(new ItemStack(Material.CRAFTING_TABLE)));
        player.performCommand("portableworkbench");
        assertEquals(2, player.getInventory().getItem(0).getAmount());
    }
}
