package com.leontab.sudo;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SudoPluginTest {

    private ServerMock server;
    private SudoPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SudoPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "sudo.use", true);
        player.addAttachment(plugin, "sudo.exempt", true);
        friend = server.addPlayer("Friend");
        friend.addAttachment(plugin, "sudo.exempt", false);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String sudo(String text) {
        player.performCommand("sudo " + text);
        return player.nextMessage();
    }

    @Test
    void nobodySpeaksForOthers() {
        assertEquals("§cYou cannot speak for others.", sudo("Friend /minecraft:tell Player hi"));
        assertTrue(SudoPlugin.isTalking("ME waves"));
        assertFalse(SudoPlugin.isTalking("spawn"));
    }

    @Test
    void ownersAreSafe() {
        assertEquals("§cYou cannot do this with Player.", sudo("Player help"));
        assertEquals("§cNobody is not online.", sudo("Nobody help"));
        assertEquals("§cThis command does not exist.", sudo("Friend nothinglikethis"));
    }
}
