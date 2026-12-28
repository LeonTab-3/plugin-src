package com.leontab.itemnames;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ItemNamesPluginTest {

    private ItemNamesPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        plugin = MockBukkit.load(ItemNamesPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "itemnames.color", true);
        player.setLevel(3);
        player.getInventory().setItemInMainHand(new ItemStack(Material.DIAMOND_SWORD));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private ItemMeta meta() {
        return player.getInventory().getItemInMainHand().getItemMeta();
    }

    @Test
    void namesCanHaveColors() {
        player.performCommand("rename &6Sun Sword");
        assertEquals("§6Sun Sword", meta().getDisplayName());
        assertEquals(2, player.getLevel());
        player.performCommand("rename");
        assertFalse(meta().hasDisplayName());
        assertEquals(2, player.getLevel());
    }

    @Test
    void descriptionsHaveLinesAndCanBeChanged() {
        player.performCommand("lore Made by me | for you");
        assertEquals(List.of("Made by me", "for you"), meta().getLore());
        player.performCommand("lore New");
        assertEquals(List.of("New"), meta().getLore());
        player.performCommand("rename Both work");
        assertEquals("Both work", meta().getDisplayName());
        player.performCommand("lore");
        assertFalse(meta().hasLore());
    }

    @Test
    void namesNeedLevelsAndHaveALimit() {
        player.performCommand("rename " + "a".repeat(41));
        player.performCommand("rename &6");
        assertFalse(meta().hasDisplayName());
        player.setLevel(0);
        player.performCommand("rename Sword");
        assertFalse(meta().hasDisplayName());
    }

    @Test
    void specialItemsStayAsTheyAre() {
        ItemStack special = new ItemStack(Material.STICK);
        ItemMeta meta = special.getItemMeta();
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "wand"), PersistentDataType.BYTE, (byte) 1);
        special.setItemMeta(meta);
        player.getInventory().setItemInMainHand(special);
        player.performCommand("rename Fake");
        assertFalse(meta().hasDisplayName());
    }
}
