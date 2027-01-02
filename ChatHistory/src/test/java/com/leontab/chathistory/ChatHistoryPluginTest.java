package com.leontab.chathistory;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ChatHistoryPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ChatHistoryPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void chat(String text, Set<Player> readers) {
        server.getPluginManager().callEvent(new AsyncPlayerChatEvent(false, player, text, readers));
        server.getScheduler().performOneTick();
    }

    @Test
    void theLastMessagesAreShown() {
        for (int i = 1; i <= 12; i++) {
            chat("Message " + i, new HashSet<>(server.getOnlinePlayers()));
        }
        chat("Secret", new HashSet<>());
        PlayerMock other = server.addPlayer();
        for (int i = 3; i <= 12; i++) {
            assertEquals("§7Player: Message " + i, other.nextMessage());
        }
        assertNull(other.nextMessage());
    }

    @Test
    void colorsAreTakenAway() {
        chat("§cHello", new HashSet<>(server.getOnlinePlayers()));
        assertEquals("§7Player: Hello", server.addPlayer().nextMessage());
    }
}
