package org.example.clearchat;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClearChatPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ClearChatPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theOldMessagesMoveOutOfSight() {
        server.dispatchCommand(server.getConsoleSender(), "clearchat");
        for (int i = 0; i < 100; i++) {
            assertEquals("", player.nextMessage());
        }
        assertEquals("[ClearChat] The chat was cleared by " + server.getConsoleSender().getName(),
                player.nextMessage());
    }

    @Test
    void everybodyIsCleared() {
        PlayerMock friend = server.addPlayer("Friend");
        server.dispatchCommand(server.getConsoleSender(), "clearchat");
        assertEquals("", player.nextMessage());
        assertEquals("", friend.nextMessage());
    }
}
