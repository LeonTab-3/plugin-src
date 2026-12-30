package com.leontab.mobeggs;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MobEggsPluginTest {

    private ServerMock server;
    private MobEggsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MobEggsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void eggsFit() {
        assertEquals(Material.COW_SPAWN_EGG, plugin.eggOf(EntityType.COW));
        assertNull(plugin.eggOf(EntityType.VILLAGER));
        assertNull(plugin.eggOf(EntityType.ARMOR_STAND));
    }

    @Test
    void lootingHelps() {
        assertEquals(0.5, plugin.chance(0), 0.001);
        assertEquals(2, plugin.chance(3), 0.001);
        assertNull(player.nextMessage());
    }
}
