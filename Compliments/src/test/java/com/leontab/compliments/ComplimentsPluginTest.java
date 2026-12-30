package com.leontab.compliments;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ComplimentsPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ComplimentsPlugin.class);
        player = server.addPlayer("Player");
        friend = server.addPlayer("Friend");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void bothFeelBetter() {
        player.performCommand("compliment Friend");
        String text = friend.nextMessage();
        assertTrue(text.startsWith("§d❤ Player: §f") && text.contains("Friend"), text);
        assertTrue(friend.hasPotionEffect(PotionEffectType.REGENERATION));
        assertTrue(player.hasPotionEffect(PotionEffectType.REGENERATION));
        player.performCommand("compliment Friend");
        assertNull(friend.nextMessage());
    }

    @Test
    void notForYourself() {
        player.performCommand("compliment Player");
        assertFalse(player.hasPotionEffect(PotionEffectType.REGENERATION));
    }
}
