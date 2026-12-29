package com.leontab.fastroads;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FastRoadsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(FastRoadsPlugin.class);
        player = server.addPlayer("Player");
        player.setLocation(new Location(player.getWorld(), 0.5, 50.9375, 0.5));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean isFastOn(Material ground) {
        player.getWorld().getBlockAt(0, 50, 0).setType(ground);
        player.removePotionEffect(PotionEffectType.SPEED);
        server.getScheduler().performTicks(5);
        return player.hasPotionEffect(PotionEffectType.SPEED);
    }

    @Test
    void onlyRoadsAreFast() {
        assertTrue(isFastOn(Material.DIRT_PATH));
        assertFalse(isFastOn(Material.GRASS_BLOCK));
    }

    @Test
    void theSpeedEndsSoonAfterTheRoad() {
        assertTrue(isFastOn(Material.DIRT_PATH));
        assertEquals(25, player.getPotionEffect(PotionEffectType.SPEED).getDuration());
    }
}
