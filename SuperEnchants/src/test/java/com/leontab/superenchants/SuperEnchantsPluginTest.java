package com.leontab.superenchants;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SuperEnchantsPluginTest {

    private ServerMock server;
    private SuperEnchantsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SuperEnchantsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private ItemStack book(int level) {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        EnchantmentStorageMeta meta = (EnchantmentStorageMeta) item.getItemMeta();
        meta.addStoredEnchant(Enchantment.DAMAGE_ALL, level, true);
        item.setItemMeta(meta);
        return item;
    }

    @Test
    void levelsHaveALimit() {
        assertEquals(6, SuperEnchantsPlugin.combine(5, 5, 5, 2));
        assertEquals(7, SuperEnchantsPlugin.combine(7, 7, 5, 2));
        assertEquals(6, SuperEnchantsPlugin.combine(6, 2, 5, 2));
        assertEquals(1, SuperEnchantsPlugin.combine(1, 1, 1, 2));
    }

    @Test
    void booksAreCombined() {
        ItemStack result = plugin.result(book(5), book(5));
        assertEquals(6, ((EnchantmentStorageMeta) result.getItemMeta()).getStoredEnchantLevel(Enchantment.DAMAGE_ALL));
        assertNull(plugin.result(book(2), book(2)));
        assertNull(plugin.result(book(5), new ItemStack(Material.STONE)));
    }
}
