package com.leontab.chatcolors;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class ChatColorsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ChatColorsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String chat(PlayerMock who) {
        AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(false, who, "Hello", new HashSet<>());
        server.getPluginManager().callEvent(event);
        return event.getMessage();
    }

    @Test
    void theColorIsRemembered() {
        assertEquals("Hello", chat(player));
        player.performCommand("chatcolor");
        player.simulateInventoryClick(player.getOpenInventory(), 3);
        assertEquals("§4You write in this color now.", player.nextMessage());
        assertEquals("§4Hello", chat(player));
        assertEquals("Hello", chat(server.addPlayer()));
    }

    @Test
    void allColorsAreThere() {
        assertEquals(15, ChatColorsPlugin.COLORS.size());
    }
}
