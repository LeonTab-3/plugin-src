package com.leontab.mobbook;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.Inventory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MobBookPluginTest {

    private ServerMock server;
    private MobBookPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MobBookPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void newMobsAreRewarded() {
        assertTrue(MobBookPlugin.KINDS.contains(EntityType.ZOMBIE));
        assertFalse(MobBookPlugin.KINDS.contains(EntityType.ARMOR_STAND));
        for (int i = 0; i < 100; i++) {
            plugin.add(player, EntityType.CAVE_SPIDER);
        }
        assertEquals("§aNew in your mob book: Cave spider", player.nextMessage());
        assertEquals("§6Cave spider: 100 defeated!", player.nextMessage());
        assertNull(player.nextMessage());
        assertEquals(6, Diamonds.count(player));
    }

    @Test
    void theAlbumShowsThem() {
        plugin.add(player, MobBookPlugin.KINDS.get(1));
        player.performCommand("mobbook");
        Inventory album = player.getOpenInventory().getTopInventory();
        assertEquals(Material.GRAY_DYE, album.getItem(0).getType());
        assertNotEquals(Material.GRAY_DYE, album.getItem(1).getType());
    }
}
