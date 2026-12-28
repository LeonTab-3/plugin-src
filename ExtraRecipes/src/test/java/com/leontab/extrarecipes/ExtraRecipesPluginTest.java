package com.leontab.extrarecipes;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ShapelessRecipe;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ExtraRecipesPluginTest {

    private ServerMock server;
    private ExtraRecipesPlugin plugin;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ExtraRecipesPlugin.class);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private ShapelessRecipe recipe(String name) {
        return (ShapelessRecipe) server.getRecipe(new NamespacedKey(plugin, name));
    }

    @Test
    void allDefaultRecipesWork() {
        for (String name : List.of("saddle", "name_tag", "cobweb", "bell", "iron_horse_armor", "golden_horse_armor",
                "diamond_horse_armor", "experience_bottle", "leather")) {
            assertNotNull(recipe(name), name);
        }
        assertEquals(8, recipe("saddle").getIngredientList().size());
        assertEquals(4, recipe("experience_bottle").getResult().getAmount());
    }

    @Test
    void wrongRecipesAreSkipped() {
        plugin.onDisable();
        plugin.getConfig().set("recipes", List.of(
                Map.of("result", "SADDLE 1", "from", List.of("LEATHER 10")),
                Map.of("result", "UNICORN 1", "from", List.of("LEATHER 1")),
                Map.of("result", "BELL 1"),
                Map.of("result", "TNT 2", "from", List.of("GUNPOWDER 3")),
                Map.of("result", "TNT 1", "from", List.of("SAND 3"))));
        plugin.onEnable();
        assertNull(recipe("saddle"));
        assertNull(recipe("bell"));
        assertEquals(Material.TNT, recipe("tnt").getResult().getType());
        assertNotNull(recipe("tnt_2"));
    }
}
