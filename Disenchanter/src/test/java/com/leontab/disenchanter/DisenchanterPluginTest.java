package com.leontab.disenchanter;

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

class DisenchanterPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private ItemStack sword;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(DisenchanterPlugin.class);
        player = server.addPlayer("Player");
        player.setGameMode(GameMode.SURVIVAL);
        sword = new ItemStack(Material.DIAMOND_SWORD);
        sword.addUnsafeEnchantment(Enchantment.FIRE_ASPECT, 2);
        player.getInventory().setItem(0, sword);
        player.getInventory().setHeldItemSlot(0);
        player.getInventory().setItem(1, new ItemStack(Material.BOOK, 2));
        player.setLevel(10);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theEnchantmentMoves() {
        player.performCommand("disenchant");
        assertEquals("§aMoved onto the book: fire aspect 2", player.nextMessage());
        assertEquals(4, player.getLevel());
        assertTrue(player.getInventory().getItemInMainHand().getEnchantments().isEmpty());
        assertEquals(1, player.getInventory().getItem(1).getAmount());
        assertTrue(player.getInventory().contains(Material.ENCHANTED_BOOK));
        player.performCommand("disenchant");
        assertEquals("§cHold an enchanted item in your hand.", player.nextMessage());
    }

    @Test
    void itCostsLevels() {
        player.setLevel(5);
        player.performCommand("disenchant");
        assertEquals("§cYou need 6 levels.", player.nextMessage());
        assertEquals(2, player.getInventory().getItem(1).getAmount());
    }
}
