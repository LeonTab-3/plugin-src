package com.leontab.firstwords;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.PlayerJoinEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FirstWordsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(FirstWordsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String join(String usual) {
        PlayerJoinEvent event = new PlayerJoinEvent(player, usual);
        server.getPluginManager().callEvent(event);
        return event.getJoinMessage();
    }

    @Test
    void theOwnTextIsUsed() {
        assertEquals("x", join("x"));
        player.performCommand("joinmessage join The king {name} is back");
        assertEquals("§aEverybody will see: §eThe king Player is back", player.nextMessage());
        assertEquals("§eThe king Player is back", join("x"));
        assertEquals("", join(""));
        player.performCommand("joinmessage join reset");
        assertEquals("x", join("x"));
    }

    @Test
    void theNameMustBeThere() {
        player.performCommand("joinmessage quit Bye");
        assertEquals("§cThe text needs {name} for your name.", player.nextMessage());
        player.performCommand("joinmessage quit {name}" + "a".repeat(80));
        assertEquals("§cUse up to 80 letters.", player.nextMessage());
    }
}
