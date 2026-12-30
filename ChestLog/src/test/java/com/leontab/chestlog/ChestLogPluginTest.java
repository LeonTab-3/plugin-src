package com.leontab.chestlog;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

class ChestLogPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        ChestLogPlugin plugin = MockBukkit.load(ChestLogPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "chestlog.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void changesAreDescribed() {
        Map<Material, Integer> before = Map.of(Material.DIAMOND, 4, Material.STONE, 1);
        Map<Material, Integer> after = Map.of(Material.DIAMOND, 3, Material.STONE, 1, Material.DIRT, 3);
        assertEquals("+3 dirt, -1 diamond", sorted(ChestLogPlugin.compare(before, after)));
        assertEquals("", ChestLogPlugin.compare(Map.of(Material.STONE, 1), Map.of(Material.STONE, 1)));
    }

    /** The order of the materials is not important. */
    private static String sorted(String text) {
        return String.join(", ", new TreeSet<>(List.of(text.split(", "))));
    }
}
