package com.leontab.goodsleep;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GoodSleepPluginTest {

    private ServerMock server;
    private GoodSleepPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(GoodSleepPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyTheMorningHelps() {
        player.setHealth(5);
        plugin.wakeUp(player, 18_000);
        assertEquals(5, player.getHealth());
        plugin.wakeUp(player, 10);
        assertEquals(20, player.getHealth());
        assertTrue(player.hasPotionEffect(PotionEffectType.SPEED));
        assertEquals("§eGood morning! You slept well.", player.nextMessage());
    }

    @Test
    void wrongEffectsAreLeftOut() {
        plugin.getConfig().set("effects", List.of("BANANA 10 1", "SPEED 60", "SPEED 0 1", "REGENERATION 10 2"));
        plugin.getConfig().set("heal", false);
        player.setHealth(5);
        plugin.wakeUp(player, 23_500);
        assertEquals(5, player.getHealth());
        assertFalse(player.hasPotionEffect(PotionEffectType.SPEED));
        assertEquals(1, player.getPotionEffect(PotionEffectType.REGENERATION).getAmplifier());
    }
}
