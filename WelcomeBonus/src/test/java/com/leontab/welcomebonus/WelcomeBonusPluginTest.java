package com.leontab.welcomebonus;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class WelcomeBonusPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(WelcomeBonusPlugin.class);
        player = server.addPlayer("Player");
        server.getPluginManager().callEvent(new PlayerJoinEvent(new PlayerMock(server, "Newbie"), ""));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void chat(PlayerMock who, String text) {
        server.getPluginManager().callEvent(new AsyncPlayerChatEvent(false, who, text, new HashSet<>()));
        server.getScheduler().performOneTick();
    }

    @Test
    void everybodyIsRewardedOnce() {
        // The mock says that nobody was here before, so the last player is always the new one
        chat(player, "this is something");
        assertNull(player.nextMessage());
        chat(player, "Hi, newbie!");
        assertEquals("§aThank you for being nice!", player.nextMessage());
        chat(player, "Welcome!");
        assertNull(player.nextMessage());
        assertTrue(player.getInventory().contains(Material.EMERALD, 1));
        assertFalse(player.getInventory().contains(Material.EMERALD, 2));
    }

    @Test
    void otherWordsDoNotCount() {
        chat(player, "hithere");
        chat(player, "This is a hint");
        assertNull(player.nextMessage());
        chat(player, "§aHELLO");
        assertEquals("§aThank you for being nice!", player.nextMessage());
    }
}
