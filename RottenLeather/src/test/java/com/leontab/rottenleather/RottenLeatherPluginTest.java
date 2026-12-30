package com.leontab.rottenleather;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.Recipe;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RottenLeatherPluginTest {

    private ServerMock server;
    private RottenLeatherPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(RottenLeatherPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void linesAreRead() {
        assertArrayEquals(new Material[]{Material.GRAVEL, Material.FLINT},
                RottenLeatherPlugin.parse("gravel = FLINT"));
        assertNull(RottenLeatherPlugin.parse("gravel"));
        assertNull(RottenLeatherPlugin.parse("gravel = nothing"));
        assertNull(RottenLeatherPlugin.parse("AIR = STONE"));
    }

    @Test
    void recipesAreAdded() {
        Recipe recipe = server.getRecipe(new NamespacedKey(plugin, "rotten_flesh"));
        assertEquals(Material.LEATHER, recipe.getResult().getType());
    }
}
