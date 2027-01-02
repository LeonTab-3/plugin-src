package com.leontab.moods;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.PlayerJoinEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MoodsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(MoodsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theMoodStandsInTheList() {
        player.performCommand("mood busy");
        assertEquals("§aEverybody sees it in the player list.", player.nextMessage());
        assertEquals("Player §c[busy]", player.getPlayerListName());
        player.performCommand("mood off");
        assertEquals("Player", player.getPlayerListName());
        player.nextMessage();
        player.performCommand("mood angry");
        assertTrue(player.nextMessage().startsWith("§eChoose one: /mood <happy|sad|"));
    }

    @Test
    void theMoodIsRemembered() {
        player.performCommand("mood MINING");
        player.setPlayerListName(null);
        server.getPluginManager().callEvent(new PlayerJoinEvent(player, ""));
        assertEquals("Player §7[mining]", player.getPlayerListName());
    }
}
