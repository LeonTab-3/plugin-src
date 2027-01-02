package com.leontab.wordchain;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WordChainPluginTest {

    private ServerMock server;
    private WordChainPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(WordChainPlugin.class);
        player = server.addPlayer("Player");
        friend = server.addPlayer("Friend");
        player.performCommand("wordchain start");
        player.nextMessage();
        friend.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theLastLetterCounts() {
        plugin.play(player, "apple");
        assertNull(player.nextMessage());
        plugin.play(player, "tiger");
        assertEquals("§atiger§7 (2) The next one begins with R.", friend.nextMessage());
        player.nextMessage();
        plugin.play(player, "river");
        assertEquals("§cLet somebody else play.", player.nextMessage());
        plugin.play(friend, "rabbit");
        player.nextMessage();
        plugin.play(player, "tiger");
        assertEquals("§cThis word was already there.", player.nextMessage());
        player.performCommand("wordchain stop");
        assertEquals("§6The chain is over. It had 3 words.", player.nextMessage());
    }

    @Test
    void onlyOneGameRuns() {
        player.performCommand("wordchain start");
        assertEquals("§cA game is already running.", player.nextMessage());
        player.performCommand("wordchain stop");
        player.nextMessage();
        player.performCommand("wordchain stop");
        assertEquals("§cNo game is running.", player.nextMessage());
        plugin.play(player, "tiger");
        assertNull(player.nextMessage());
    }
}
