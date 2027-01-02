package com.leontab.illegalitems;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IllegalItemsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        IllegalItemsPlugin plugin = MockBukkit.load(IllegalItemsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "illegalitems.alerts", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void impossibleItemsAreRepaired() {
        ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
        sword.addUnsafeEnchantment(Enchantment.DAMAGE_ALL, 100);
        sword.addUnsafeEnchantment(Enchantment.DURABILITY, 3);
        player.getInventory().setItem(0, sword);
        player.getInventory().setItem(1, new ItemStack(Material.BEDROCK, 5));
        player.getInventory().setItem(2, new ItemStack(Material.DIRT, 64));
        server.getScheduler().performTicks(100);
        ItemStack repaired = player.getInventory().getItem(0);
        assertEquals(5, repaired.getEnchantmentLevel(Enchantment.DAMAGE_ALL));
        assertEquals(3, repaired.getEnchantmentLevel(Enchantment.DURABILITY));
        assertNull(player.getInventory().getItem(1));
        assertEquals(64, player.getInventory().getItem(2).getAmount());
        assertTrue(player.nextMessage().contains("sharpness 100"));
    }

    @Test
    void someMayHaveEverything() {
        player.getInventory().setItem(1, new ItemStack(Material.BEDROCK, 5));
        player.setGameMode(GameMode.CREATIVE);
        server.getScheduler().performTicks(100);
        assertNotNull(player.getInventory().getItem(1));
        player.setGameMode(GameMode.SURVIVAL);
        player.addAttachment(server.getPluginManager().getPlugin("IllegalItems"), "illegalitems.bypass", true);
        server.getScheduler().performTicks(100);
        assertNotNull(player.getInventory().getItem(1));
    }
}
