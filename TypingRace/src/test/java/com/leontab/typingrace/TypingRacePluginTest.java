package com.leontab.typingrace;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TypingRacePluginTest {

    private ServerMock server;
    private TypingRacePlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(TypingRacePlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void say(String text) {
        AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(false, player, text, new HashSet<>(Set.of(player)));
        server.getPluginManager().callEvent(event);
        server.getScheduler().performOneTick();
    }

    @Test
    void theFirstRightSentenceWins() {
        plugin.start("one two three");
        assertEquals("§6Type this: §fone\u200b two\u200b three", player.nextMessage());
        say("one two");
        assertNull(player.nextMessage());
        say("one\u200b two\u200b three");
        assertEquals("§cCopying is not typing.", player.nextMessage());
        say("One two three");
        assertTrue(player.nextMessage().startsWith("§6Player wins with "));
        player.performCommand("typingrace");
        assertTrue(player.nextMessage().startsWith("§cWait "));
    }

    @Test
    void aRaceEnds() {
        plugin.start("one two three");
        player.nextMessage();
        server.getScheduler().performTicks(60 * 20);
        assertEquals("§eNobody was fast enough.", player.nextMessage());
    }
}
