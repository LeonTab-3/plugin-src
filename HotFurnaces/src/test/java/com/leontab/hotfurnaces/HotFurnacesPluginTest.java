package com.leontab.hotfurnaces;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HotFurnacesPluginTest {

    private ServerMock server;
    private HotFurnacesPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(HotFurnacesPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void lavaIsTheHottest() {
        assertEquals(2.5, plugin.speedOf(Material.LAVA));
        assertEquals(1.5, plugin.speedOf(Material.MAGMA_BLOCK));
        assertEquals(1, plugin.speedOf(Material.STONE));
        assertEquals(80, HotFurnacesPlugin.faster(200, 2.5));
        assertEquals(133, HotFurnacesPlugin.faster(200, 1.5));
    }

    @Test
    void wrongNumbersAreLimited() {
        plugin.getConfig().set("lava-speed", -3);
        assertEquals(1, plugin.speedOf(Material.LAVA));
        plugin.getConfig().set("lava-speed", 1000);
        assertEquals(20, plugin.speedOf(Material.LAVA));
    }
}
