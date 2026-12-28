package com.leontab.mentions;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MentionsPluginTest {

    private ServerMock server;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(MentionsPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void write(String message) {
        server.getPluginManager().callEvent(new AsyncPlayerChatEvent(false, alice, message,
                new HashSet<>(List.of(alice, bob))));
        server.getScheduler().performOneTick();
    }

    @Test
    void onlyWholeNamesCount() {
        assertTrue(MentionsPlugin.mentions("hey bob!", "Bob"));
        assertTrue(MentionsPlugin.mentions("@Bob, come here", "Bob"));
        assertFalse(MentionsPlugin.mentions("Bobby is here", "Bob"));
        assertFalse(MentionsPlugin.mentions("_Bob_", "Bob"));
    }

    @Test
    void theMentionedPlayerHearsASound() {
        write("Alice says hi to Bob");
        assertEquals(1, bob.getHeardSounds().size());
        assertTrue(alice.getHeardSounds().isEmpty());
    }

    @Test
    void theSoundCanBeTurnedOff() {
        bob.performCommand("mentions");
        write("Bob?");
        assertTrue(bob.getHeardSounds().isEmpty());
        bob.performCommand("mentions");
        write("Bob?");
        assertEquals(1, bob.getHeardSounds().size());
    }
}
