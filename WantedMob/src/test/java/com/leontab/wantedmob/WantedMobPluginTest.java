package com.leontab.wantedmob;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WantedMobPluginTest {

    private ServerMock server;
    private WantedMobPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(WantedMobPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void tenKillsPay() {
        EntityType wanted = plugin.wantedOn(100);
        EntityType other = plugin.wantedOn(101);
        assertNotEquals(wanted, other);
        for (int i = 0; i < 9; i++) {
            plugin.count(player, wanted, 100);
            plugin.count(player, other, 100);
        }
        assertNull(player.nextMessage());
        plugin.count(player, wanted, 100);
        assertEquals("§aWell done! You get 3 diamonds.", player.nextMessage());
    }

    @Test
    void theDayHasALimit() {
        for (int i = 0; i < 100; i++) {
            plugin.count(player, plugin.wantedOn(100), 100);
        }
        assertTrue(player.getInventory().contains(Material.DIAMOND, 9));
        assertFalse(player.getInventory().contains(Material.DIAMOND, 10));
    }
}
