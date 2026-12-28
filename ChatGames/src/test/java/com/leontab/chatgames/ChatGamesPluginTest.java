package com.leontab.chatgames;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class ChatGamesPluginTest {

    private static final Riddle RIDDLE = new Riddle("What is 1 + 1?", "2");

    private ServerMock server;
    private ChatGamesPlugin plugin;
    private PlayerMock fast;
    private PlayerMock slow;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ChatGamesPlugin.class);
        fast = server.addPlayer("Fast");
        slow = server.addPlayer("Slow");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void say(PlayerMock player, String message) {
        plugin.onChat(new AsyncPlayerChatEvent(false, player, message, new HashSet<>()));
        server.getScheduler().performOneTick();
    }

    @Test
    void onlyTheFastestWins() {
        plugin.start(RIDDLE);
        say(slow, "3");
        say(fast, " 2 ");
        say(slow, "2");
        assertFalse(fast.getInventory().isEmpty());
        assertTrue(slow.getInventory().isEmpty());
    }

    @Test
    void lateAnswersDoNotCount() {
        plugin.start(RIDDLE);
        server.getScheduler().performTicks(60 * 20);
        say(fast, "2");
        assertTrue(fast.getInventory().isEmpty());
    }

    @Test
    void mathRiddlesAreCorrect() {
        for (int seed = 0; seed < 50; seed++) {
            Riddle riddle = Riddle.math(new Random(seed));
            String[] numbers = riddle.question().replaceAll("[^0-9]+", " ").trim().split(" ");
            int expected = Integer.parseInt(numbers[0]) * Integer.parseInt(numbers[1]) + Integer.parseInt(numbers[2]);
            assertTrue(riddle.isSolvedBy(String.valueOf(expected)));
        }
    }

    @Test
    void scrambledWordsAreMixed() {
        Riddle riddle = Riddle.scrambled("diamond", new Random(1));
        assertFalse(riddle.question().contains("diamond"));
        assertTrue(riddle.isSolvedBy("Diamond"));
    }
}
