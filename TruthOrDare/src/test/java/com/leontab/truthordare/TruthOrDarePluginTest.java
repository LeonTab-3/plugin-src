package com.leontab.truthordare;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TruthOrDarePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(TruthOrDarePlugin.class);
        player = server.addPlayer("Player");
        friend = server.addPlayer("Friend");
        player.performCommand("truthordare join");
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theChosenPlayerDecides() {
        player.performCommand("truthordare spin");
        assertEquals("§cYou need more players.", player.nextMessage());
        friend.performCommand("truthordare join");
        player.nextMessage();
        player.performCommand("truthordare spin");
        assertEquals("§6Friend, truth or dare? /truth or /dare", player.nextMessage());
        player.performCommand("truth");
        assertEquals("§cIt is not your turn.", player.nextMessage());
        friend.performCommand("dare");
        assertTrue(player.nextMessage().startsWith("§6Friend has to do this: §f"));
    }

    @Test
    void leavingFreesTheTurn() {
        friend.performCommand("truthordare join");
        player.performCommand("truthordare spin");
        player.nextMessage();
        player.nextMessage();
        friend.disconnect();
        assertEquals("§6Friend left the game.", player.nextMessage());
        player.performCommand("truthordare spin");
        assertEquals("§cYou need more players.", player.nextMessage());
    }
}
