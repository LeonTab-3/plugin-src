package com.leontab.hangman;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HangmanPluginTest {

    private ServerMock server;
    private HangmanPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(HangmanPlugin.class);
        player = server.addPlayer("Player");
        plugin.start("beacon");
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String guess(String text) {
        player.performCommand("hangman " + text);
        return player.nextMessage();
    }

    @Test
    void lettersAreShown() {
        assertEquals("§e_ _ _ _ _ _§7  (8 mistakes left)", player.nextMessage());
        assertEquals("§fPlayer says a. §e_ _ a _ _ _§7  (8 mistakes left, tried: a)", guess("a"));
        assertEquals("§fPlayer says x. §e_ _ a _ _ _§7  (7 mistakes left, tried: a x)", guess("X"));
        assertEquals("§cChoose a new letter.", guess("a"));
    }

    @Test
    void theWordWinsAtOnce() {
        player.nextMessage();
        assertEquals("§aPlayer found the word: beacon", guess("beacon"));
        assertTrue(player.getInventory().contains(Material.GOLD_INGOT, 2));
    }

    @Test
    void tooManyMistakesLose() {
        player.nextMessage();
        for (String letter : "dfghijk".split("")) {
            guess(letter);
        }
        assertEquals("§cThe man hangs. The word was beacon.", guess("wrong"));
    }
}
