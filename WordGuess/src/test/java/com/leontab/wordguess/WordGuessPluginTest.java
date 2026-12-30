package com.leontab.wordguess;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class WordGuessPluginTest {

    private ServerMock server;
    private WordGuessPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(WordGuessPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void lettersAreColoredOnce() {
        assertEquals("§aS§aT§aO§aN§aE", WordGuessPlugin.color("stone", "stone"));
        assertEquals("§7H§eO§eT§7L§aE", WordGuessPlugin.color("stone", "hotle"));
        // The word has two P, so only two of the four get a color
        assertEquals("§eP§aP§aP§7P§7X".replaceFirst("§e", "§7"), WordGuessPlugin.color("apple", "ppppx"));
    }

    @Test
    void everybodyPlaysOnceADay() {
        String word = plugin.wordOf(LocalDate.now().toEpochDay());
        player.performCommand("wordguess " + word);
        player.nextMessage();
        assertEquals("§aPlayer found the word of today with 1 tries!", player.nextMessage());
        player.performCommand("wordguess apple");
        assertTrue(player.nextMessage().startsWith("§cYou already played"));
    }
}
