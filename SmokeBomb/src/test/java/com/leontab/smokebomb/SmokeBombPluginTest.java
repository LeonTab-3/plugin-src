package com.leontab.smokebomb;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SmokeBombPluginTest {

    private ServerMock server;
    private SmokeBombPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SmokeBombPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "smokebomb.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void enemiesAreBlind() {
        PlayerMock near = server.addPlayer();
        PlayerMock far = server.addPlayer();
        Location place = new Location(player.getWorld(), 0, 5, 0);
        player.setLocation(place);
        near.setLocation(place.clone().add(2, 0, 0));
        far.setLocation(place.clone().add(20, 0, 0));
        plugin.affect(place, player);
        assertTrue(player.hasPotionEffect(PotionEffectType.INVISIBILITY));
        assertFalse(player.hasPotionEffect(PotionEffectType.BLINDNESS));
        assertTrue(near.hasPotionEffect(PotionEffectType.BLINDNESS));
        assertFalse(far.hasPotionEffect(PotionEffectType.BLINDNESS));
    }
}
