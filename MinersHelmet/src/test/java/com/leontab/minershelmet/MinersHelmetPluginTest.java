package com.leontab.minershelmet;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MinersHelmetPluginTest {

    private ServerMock server;
    private MinersHelmetPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MinersHelmetPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "minershelmet.give", true);
        player.performCommand("minershelmet");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Material atHead() {
        server.getScheduler().performTicks(4);
        return player.getEyeLocation().getBlock().getType();
    }

    @Test
    void theLightFollows() {
        assertEquals(Material.AIR, atHead());
        player.getInventory().setHelmet(player.getInventory().getItemInMainHand());
        assertEquals(Material.LIGHT, atHead());
        Block old = player.getEyeLocation().getBlock();
        player.setLocation(player.getLocation().add(3, 0, 0));
        assertEquals(Material.LIGHT, atHead());
        assertEquals(Material.AIR, old.getType());
        player.getInventory().setHelmet(null);
        assertEquals(Material.AIR, atHead());
        assertTrue(plugin.lights.isEmpty());
    }

    @Test
    void nothingStaysBehind() {
        player.getInventory().setHelmet(player.getInventory().getItemInMainHand());
        atHead();
        server.getPluginManager().disablePlugin(plugin);
        assertEquals(Material.AIR, player.getEyeLocation().getBlock().getType());
    }
}
