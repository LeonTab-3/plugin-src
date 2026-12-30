package com.leontab.piano;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Sound;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PianoPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Keys game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(PianoPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("piano");
        game = (Keys) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theNotesAreRight() {
        assertEquals(1, Keys.pitch(12), 0.001);
        assertEquals(2, Keys.pitch(24), 0.001);
        assertEquals(0.5, Keys.pitch(0), 0.001);
        assertEquals(1, Keys.note(27));
        assertEquals(2, Keys.note(18));
        assertEquals(-1, Keys.note(20));
        assertEquals(-1, Keys.note(9));
    }

    @Test
    void everybodyHearsIt() {
        PlayerMock friend = server.addPlayer();
        game.click(player, 2, false);
        assertEquals(Keys.Voice.BELL, game.voice);
        game.click(player, 30, false);
        friend.assertSoundHeard(Sound.BLOCK_NOTE_BLOCK_BELL);
    }
}
