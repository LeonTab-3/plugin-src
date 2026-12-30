package com.leontab.riddles;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class RiddlesPluginTest {

    private ServerMock server;
    private RiddlesPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(RiddlesPlugin.class);
        player = server.addPlayer("Player");
        plugin.ask("What = is it? = Towel|a towel");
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
    void theFirstRightAnswerWins() {
        PlayerMock other = server.addPlayer();
        assertEquals("§6Riddle: §eWhat = is it?", player.nextMessage());
        chat(other, "a bottle");
        assertNull(player.nextMessage());
        chat(player, "A Towel!");
        assertEquals("§aPlayer solved the riddle: a towel", player.nextMessage());
        chat(other, "towel");
        assertNull(player.nextMessage());
        assertTrue(player.getInventory().contains(Material.DIAMOND));
        assertTrue(other.getInventory().isEmpty());
    }

    @Test
    void theAnswerIsToldLater() {
        player.nextMessage();
        plugin.ask("Who? = me");
        assertEquals("§7Nobody solved the last riddle. The answer was: towel", player.nextMessage());
    }
}
