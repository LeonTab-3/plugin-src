package com.leontab.chatguard;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class ChatGuardPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        ChatGuardPlugin plugin = MockBukkit.load(ChatGuardPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private AsyncPlayerChatEvent write(String text) {
        AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(false, player, text, new HashSet<>());
        server.getPluginManager().callEvent(event);
        return event;
    }

    @Test
    void shoutingBecomesQuiet() {
        assertEquals("give me diamonds", write("GIVE ME DIAMONDS").getMessage());
        assertEquals("Hello Steve", write("Hello Steve").getMessage());
        assertEquals("OK", write("OK").getMessage());
    }

    @Test
    void messagesAreNotRepeated() {
        assertFalse(write("hello").isCancelled());
        assertTrue(write("Hello").isCancelled());
        assertFalse(write("hello again").isCancelled());
        assertFalse(write("hello").isCancelled());
    }

    @Test
    void advertisingIsBlocked() {
        assertTrue(write("join play.example.net now").isCancelled());
        assertTrue(write("join 203.0.113.7:25565").isCancelled());
        assertFalse(write("look at www.youtube.com/watch").isCancelled());
        assertTrue(write("look at fakeyoutube.com").isCancelled());
    }
}
