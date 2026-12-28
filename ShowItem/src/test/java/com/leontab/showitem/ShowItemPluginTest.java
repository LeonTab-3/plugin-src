package com.leontab.showitem;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class ShowItemPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ShowItemPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String write(String message) {
        AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(false, player, message, new HashSet<>());
        server.getPluginManager().callEvent(event);
        return event.getMessage();
    }

    @Test
    void theItemReplacesTheWord() {
        player.getInventory().setItemInMainHand(new ItemStack(Material.OAK_LOG, 12));
        assertEquals("I sell §b[12x Oak Log]§r cheap", write("I sell [Item] cheap"));
        assertEquals("No items here", write("No items here"));
    }

    @Test
    void namesAndEnchantmentsAreShown() {
        ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
        sword.addUnsafeEnchantment(Enchantment.FIRE_ASPECT, 2);
        player.getInventory().setItemInMainHand(sword);
        assertEquals("§b[Diamond Sword with Fire Aspect 2]§r", write("[item]"));
        ItemMeta meta = sword.getItemMeta();
        meta.setDisplayName("§6Cost$ 1");
        sword.setItemMeta(meta);
        player.getInventory().setItemInMainHand(sword);
        assertEquals("§b[Cost$ 1 with Fire Aspect 2]§r", write("[item]"));
    }

    @Test
    void anEmptyHandIsNothing() {
        assertEquals("§7[nothing]§r", write("[item]"));
    }
}
