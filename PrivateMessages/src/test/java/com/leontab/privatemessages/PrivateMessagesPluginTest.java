package com.leontab.privatemessages;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrivateMessagesPluginTest {

    private PrivateMessagesPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        plugin = MockBukkit.load(PrivateMessagesPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void messagesArriveAndCanBeAnswered() {
        alice.performCommand("msg Bob hello you");
        assertEquals("§dTo Bob: §fhello you", alice.nextMessage());
        assertEquals("§dFrom Alice: §fhello you", bob.nextMessage());
        bob.performCommand("r hi");
        assertEquals("§dFrom Bob: §fhi", alice.nextMessage());
    }

    @Test
    void nobodyToAnswer() {
        alice.performCommand("r hi");
        assertEquals("§cThere is nobody to answer.", alice.nextMessage());
    }

    @Test
    void ignoredPlayersCannotWrite() {
        bob.performCommand("ignore Alice");
        bob.nextMessage();
        assertTrue(plugin.ignores(bob, alice));
        alice.performCommand("msg Bob hello");
        assertEquals("§cBob does not want messages from you.", alice.nextMessage());
        assertNull(bob.nextMessage());
        bob.performCommand("ignore alice");
        assertFalse(plugin.ignores(bob, alice));
    }

    @Test
    void ignoringSurvivesARestart() {
        bob.performCommand("ignore Alice");
        plugin.onEnable();
        assertTrue(plugin.ignores(bob, alice));
    }

    @Test
    void theTeamCannotBeIgnored() {
        alice.addAttachment(plugin, "privatemessages.bypass", true);
        bob.performCommand("ignore Alice");
        assertFalse(plugin.ignores(bob, alice));
    }
}
