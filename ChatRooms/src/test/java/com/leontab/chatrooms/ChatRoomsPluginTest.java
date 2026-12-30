package com.leontab.chatrooms;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class ChatRoomsPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ChatRoomsPlugin.class);
        player = server.addPlayer("Player");
        friend = server.addPlayer("Friend");
        player.performCommand("room join Builders secret");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean chat(String text) {
        AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(false, player, text, new HashSet<>());
        server.getPluginManager().callEvent(event);
        return event.isCancelled();
    }

    @Test
    void onlyTheRoomHearsIt() {
        friend.performCommand("room join builders");
        assertEquals("§cThis password is wrong.", friend.nextMessage());
        chat("Hello");
        assertNull(friend.nextMessage());
        friend.performCommand("room join builders secret");
        assertEquals("§d[Builders] §fFriend joined.", friend.nextMessage());
        assertTrue(chat("Hello"));
        assertEquals("§d[Builders] §fPlayer: Hello", friend.nextMessage());
        assertFalse(chat("!Hello all"));
    }

    @Test
    void emptyRoomsDisappear() {
        player.performCommand("room leave");
        assertFalse(chat("Hello"));
        friend.performCommand("room join builders other");
        assertEquals("§d[Builders] §fFriend joined.".replace("B", "b"), friend.nextMessage());
    }
}
