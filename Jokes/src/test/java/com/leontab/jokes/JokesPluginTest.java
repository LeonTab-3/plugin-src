package com.leontab.jokes;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JokesPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        JokesPlugin plugin = MockBukkit.load(JokesPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "jokes.remove", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theBestJokeIsOnTop() {
        player.performCommand("joke like");
        assertEquals("§cNobody has told a joke.", player.nextMessage());
        for (int i = 1; i <= 4; i++) {
            player.performCommand("joke remove " + i);
            player.nextMessage();
        }
        player.performCommand("joke add A better one");
        assertEquals("§aYour joke has the number 5.", player.nextMessage());
        player.performCommand("joke");
        assertTrue(player.nextMessage().startsWith("§6[#5] §fA better one"));
        player.performCommand("joke like");
        player.performCommand("joke like");
        assertEquals("§aYou like joke #5.", player.nextMessage());
        assertEquals("§eYou already like this joke.", player.nextMessage());
        player.performCommand("joke add Another good one");
        player.nextMessage();
        player.performCommand("joke top");
        player.nextMessage();
        assertEquals("§e1x §fA better one", player.nextMessage());
        assertEquals("§e0x §fAnother good one", player.nextMessage());
    }

    @Test
    void onlySomeMayRemoveJokes() {
        PlayerMock other = server.addPlayer("Other");
        assertFalse(other.performCommand("joke remove 1"));
        player.performCommand("joke remove 99");
        assertEquals("§cThere is no joke with this number.", player.nextMessage());
        assertFalse(player.performCommand("joke add short"));
    }
}
