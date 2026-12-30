package com.leontab.lostandfound;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.event.entity.ItemDespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LostAndFoundPluginTest {

    private ServerMock server;
    private LostAndFoundPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LostAndFoundPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void lose(Material material, int amount) {
        Item item = player.getWorld().dropItem(player.getLocation(), new ItemStack(material, amount));
        server.getPluginManager().callEvent(new ItemDespawnEvent(item, item.getLocation()));
    }

    @Test
    void lostThingsCanBeTaken() {
        lose(Material.DIAMOND, 3);
        lose(Material.DIRT, 64);
        lose(Material.EMERALD, 1);
        assertEquals(2, plugin.items.size());
        player.performCommand("lostandfound");
        Box box = (Box) player.getOpenInventory().getTopInventory().getHolder();
        Box second = new Box(plugin);
        box.click(player, 0, false);
        assertTrue(player.getInventory().contains(Material.DIAMOND, 3));
        second.click(player, 0, false); // The diamonds are already gone
        assertFalse(player.getInventory().contains(Material.EMERALD));
        second.click(player, 0, false);
        assertTrue(player.getInventory().contains(Material.EMERALD));
        assertTrue(plugin.items.isEmpty());
    }

    @Test
    void theOldestItemMakesRoom() {
        for (int i = 1; i <= 55; i++) {
            lose(Material.STICK, i);
        }
        assertEquals(54, plugin.items.size());
        assertEquals(2, plugin.items.get(0).getAmount());
    }
}
