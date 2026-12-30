package com.leontab.playernotes;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerNotesPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        PlayerNotesPlugin plugin = MockBukkit.load(PlayerNotesPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "playernotes.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void notesCanBeReadAndDeleted() {
        player.performCommand("note Bob Asked for free diamonds");
        player.performCommand("note Bob Was friendly");
        player.nextMessage();
        player.nextMessage();
        player.performCommand("note bob");
        assertEquals("§6Notes about bob:", player.nextMessage());
        assertTrue(player.nextMessage().endsWith("Player: Asked for free diamonds"));
        player.nextMessage();
        player.performCommand("note Bob delete 1");
        player.nextMessage();
        player.performCommand("note Bob");
        player.nextMessage();
        assertTrue(player.nextMessage().endsWith("Was friendly"));
        assertNull(player.nextMessage());
    }

    @Test
    void theTeamIsTold() {
        player.performCommand("note Bob Be careful");
        player.nextMessage();
        PlayerMock bob = server.addPlayer("Bob");
        assertTrue(player.nextMessage().contains("1 notes about Bob"));
        assertNull(bob.nextMessage());
    }
}
