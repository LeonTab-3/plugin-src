package com.leontab.flashbang;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FlashBangPluginTest {

    private ServerMock server;
    private FlashBangPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(FlashBangPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "flashbang.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean isBlind(float yaw) {
        PlayerMock victim = server.addPlayer();
        victim.setLocation(new Location(player.getWorld(), 0, 5, 0, yaw, 0));
        plugin.blind(new Location(player.getWorld(), 0, 6, 5));
        return victim.hasPotionEffect(PotionEffectType.BLINDNESS);
    }

    @Test
    void lookingAwayHelps() {
        assertTrue(isBlind(0));
        assertFalse(isBlind(180));
        assertTrue(isBlind(45));
    }

    @Test
    void farAwayPlayersSeeEverything() {
        PlayerMock victim = server.addPlayer();
        victim.setLocation(new Location(player.getWorld(), 0, 5, -40, 0, 0));
        plugin.blind(new Location(player.getWorld(), 0, 6, 5));
        assertFalse(victim.hasPotionEffect(PotionEffectType.BLINDNESS));
    }
}
