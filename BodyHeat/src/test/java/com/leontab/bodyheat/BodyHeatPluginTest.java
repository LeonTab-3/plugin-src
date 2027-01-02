package com.leontab.bodyheat;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BodyHeatPluginTest {

    private ServerMock server;
    private BodyHeatPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BodyHeatPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void thePlaceCounts() {
        assertEquals(0, BodyHeatPlugin.goal(0.8, false, true, false, 0, 0, 0));
        assertEquals(-110, BodyHeatPlugin.goal(0, false, true, false, 0, 0, 0));
        assertEquals(-10, BodyHeatPlugin.goal(0, false, true, false, 0, 4, 0));
        assertEquals(-20, BodyHeatPlugin.goal(0, false, true, false, 14, 0, 0));
        assertEquals(130, BodyHeatPlugin.goal(2, false, true, false, 0, 0, 4));
        assertEquals(0, BodyHeatPlugin.goal(2, false, true, true, 0, 0, 4));
        assertEquals(-25, BodyHeatPlugin.goal(2, true, true, false, 0, 0, 0));
    }

    @Test
    void freezingHurts() {
        for (int i = 0; i < 25; i++) {
            plugin.change(player, -110);
        }
        assertTrue(player.hasPotionEffect(PotionEffectType.SLOW));
        assertEquals(19, player.getHealth());
        player.performCommand("bodyheat");
        assertEquals("§bYour heat: -100 (freezing)", player.nextMessage());
        plugin.change(player, 0);
        player.performCommand("bodyheat");
        assertEquals("§bYour heat: -96 (very cold)", player.nextMessage());
    }
}
