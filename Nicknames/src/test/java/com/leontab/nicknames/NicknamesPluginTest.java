package com.leontab.nicknames;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NicknamesPluginTest {

    private NicknamesPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        plugin = MockBukkit.load(NicknamesPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        for (PlayerMock player : new PlayerMock[]{alice, bob}) {
            player.addAttachment(plugin, "nicknames.use", true);
            player.addAttachment(plugin, "nicknames.color", true);
        }
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void nicknamesCanHaveColorsAndBeTurnedOff() {
        alice.performCommand("nick &6Queen");
        assertEquals("*§6Queen§r", alice.getDisplayName());
        alice.performCommand("nick off");
        assertEquals("Alice", alice.getDisplayName());
    }

    @Test
    void nobodyCanPretendToBeSomebodyElse() {
        alice.performCommand("nick bob");
        assertEquals("Alice", alice.getDisplayName());
        alice.performCommand("nick &cB&cob");
        assertEquals("Alice", alice.getDisplayName());
        alice.performCommand("nick Queen");
        bob.performCommand("nick &6queen");
        assertEquals("Bob", bob.getDisplayName());
    }

    @Test
    void strangeNamesAreForbidden() {
        for (String nick : new String[]{"a", "&kHidden", "Way_too_long_for_a_name", "Ärger!"}) {
            alice.performCommand("nick " + nick);
            assertEquals("Alice", alice.getDisplayName());
        }
    }

    @Test
    void realNamesCanBeFound() {
        alice.performCommand("nick &6Queen");
        bob.performCommand("realname *queen");
        assertEquals("§equeen is Alice.", bob.nextMessage());
    }
}
