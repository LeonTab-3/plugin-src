package com.leontab.nightgoggles;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NightGogglesPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        NightGogglesPlugin plugin = MockBukkit.load(NightGogglesPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "nightgoggles.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theEffectBelongsToTheHelmet() {
        player.performCommand("nightgoggles");
        server.getScheduler().performTicks(20);
        assertFalse(player.hasPotionEffect(PotionEffectType.NIGHT_VISION));
        player.getInventory().setHelmet(player.getInventory().getItem(0));
        server.getScheduler().performTicks(20);
        assertTrue(player.hasPotionEffect(PotionEffectType.NIGHT_VISION));
        player.getInventory().setHelmet(null);
        server.getScheduler().performTicks(20);
        assertFalse(player.hasPotionEffect(PotionEffectType.NIGHT_VISION));
    }

    @Test
    void realPotionsStay() {
        player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 3600, 0));
        server.getScheduler().performTicks(20);
        assertTrue(player.hasPotionEffect(PotionEffectType.NIGHT_VISION));
    }
}
