package org.example.chatcooldown;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class ChatCooldownPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ChatCooldownPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean canChat(Player who) {
        AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(false, who, "Hello", new HashSet<>());
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void everybodyHasToWait() {
        assertTrue(canChat(player));
        assertFalse(canChat(player));
        assertEquals("§cYou must wait 5 more seconds before chatting again.", player.nextMessage());
        assertTrue(canChat(server.addPlayer("Friend")));
    }

    @Test
    void joiningAgainDoesNotHelp() {
        assertTrue(canChat(player));
        player.disconnect();
        player.reconnect();
        assertFalse(canChat(player));
    }
}
