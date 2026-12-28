package com.leontab.emotes;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmotesPluginTest {

    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        MockBukkit.load(EmotesPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        bob.teleport(alice.getLocation());
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void everybodyCloseSeesTheEmote() {
        alice.performCommand("emote hug Bob");
        assertEquals("§dAlice hugs Bob.", bob.nextMessage());
        assertEquals("§dAlice hugs Bob.", alice.nextMessage());
    }

    @Test
    void playersFarAwayDoNot() {
        bob.teleport(alice.getLocation().add(100, 0, 0));
        alice.performCommand("emote wave");
        assertEquals("§eAlice waves.", alice.nextMessage());
        assertNull(bob.nextMessage());
        alice.performCommand("emote hug Bob");
        assertEquals("§cYou need another player close to you.", alice.nextMessage());
    }

    @Test
    void wrongUseIsExplained() {
        alice.performCommand("emote hug");
        assertEquals("§cYou need another player for this: /emote hug <player>", alice.nextMessage());
        alice.performCommand("emote");
        assertEquals("§eEmotes: cry, dance, highfive, hug, laugh, wave", alice.nextMessage());
    }

    @Test
    void spammingIsStopped() {
        alice.performCommand("emote cry");
        alice.performCommand("emote cry");
        assertNotNull(bob.nextMessage());
        assertNull(bob.nextMessage());
    }
}
