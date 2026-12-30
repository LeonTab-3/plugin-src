package com.leontab.emoji;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmojiPluginTest {

    private ServerMock server;
    private EmojiPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(EmojiPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void wordsBecomeSymbols() {
        assertEquals("I ❤ you ❤", plugin.replace("I :heart: you :heart:"));
        assertEquals("12:30:45", plugin.replace("12:30:45"));
        assertEquals(":unknown:", plugin.replace(":unknown:"));
    }

    @Test
    void theListShowsThem() {
        player.performCommand("emoji");
        player.nextMessage();
        assertTrue(player.nextMessage().contains("§f★§7 :star:"));
    }
}
