package com.leontab.dreams;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DreamsPluginTest {

    private ServerMock server;
    private DreamsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DreamsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void dreamsComeTrue() {
        plugin.dream(player, "You ran fast. | SPEED 120", false);
        assertEquals("§dYou had a dream: §7You ran fast.", player.nextMessage());
        assertEquals(2400, player.getPotionEffect(PotionEffectType.SPEED).getDuration());
    }

    @Test
    void wrongEffectsAreOnlyText() {
        plugin.dream(player, "You sank. | NONSENSE 3", true);
        assertEquals("§4You had a nightmare: §7You sank.", player.nextMessage());
        plugin.dream(player, "Nothing happened.", false);
        assertTrue(player.getActivePotionEffects().isEmpty());
    }

    @Test
    void allDreamsInTheConfigWork() {
        for (String line : plugin.getConfig().getStringList("dreams")) {
            plugin.dream(player, line, false);
        }
        assertEquals(5, player.getActivePotionEffects().size());
    }
}
