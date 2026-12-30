package com.leontab.horoscope;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HoroscopePluginTest {

    private ServerMock server;
    private HoroscopePlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(HoroscopePlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void aDayAlwaysHasTheSameAnswer() {
        plugin.show(player, 100);
        String first = player.nextMessage();
        player.nextMessage();
        plugin.show(player, 100);
        assertEquals(first, player.nextMessage());
    }

    @Test
    void luckyDaysHelp() {
        long day = 1;
        while (HoroscopePlugin.stars(player.getUniqueId(), day).nextInt(5) + 1 >= 4) {
            day++;
        }
        plugin.show(player, day);
        assertFalse(player.hasPotionEffect(PotionEffectType.LUCK));
        while (HoroscopePlugin.stars(player.getUniqueId(), day).nextInt(5) + 1 < 4) {
            day++;
        }
        plugin.show(player, day);
        assertTrue(player.hasPotionEffect(PotionEffectType.LUCK));
        player.removePotionEffect(PotionEffectType.LUCK);
        plugin.show(player, day);
        assertFalse(player.hasPotionEffect(PotionEffectType.LUCK));
    }
}
