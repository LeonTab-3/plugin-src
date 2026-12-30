package com.leontab.biometitles;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.block.Biome;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BiomeTitlesPluginTest {

    private ServerMock server;
    private BiomeTitlesPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BiomeTitlesPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String title(Biome biome) {
        player.getLocation().getBlock().setBiome(biome);
        plugin.check(player);
        return player.nextTitle();
    }

    @Test
    void newBiomesAreSpecial() {
        assertEquals("§6Dark Forest", title(Biome.DARK_FOREST));
        assertNull(title(Biome.DARK_FOREST));
        assertEquals("§6Desert", title(Biome.DESERT));
        assertEquals("§fDark Forest", title(Biome.DARK_FOREST));
    }

    @Test
    void itCanBeTurnedOff() {
        player.performCommand("biometitles");
        assertNull(title(Biome.SWAMP));
    }
}
