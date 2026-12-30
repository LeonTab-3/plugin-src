package com.leontab.musicbox;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MusicBoxPluginTest {

    private ServerMock server;
    private MusicBoxPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MusicBoxPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void notesAreRead() {
        assertEquals(List.of(new MusicBoxPlugin.Note(6, 1), new MusicBoxPlugin.Note(7, 2), new MusicBoxPlugin.Note(-1,
                1),
                new MusicBoxPlugin.Note(11, 1), new MusicBoxPlugin.Note(18, 1)), MusicBoxPlugin.parse("c c#2 - f C"));
        assertNull(MusicBoxPlugin.parse("c x"));
        for (String name : List.of("joy", "twinkle", "jacob")) {
            assertNotNull(MusicBoxPlugin.parse(plugin.getConfig().getString("songs." + name)));
        }
    }

    @Test
    void songsEnd() {
        player.performCommand("music joy");
        assertEquals("§aNow playing: joy", player.nextMessage());
        server.getScheduler().performTicks(20);
        assertTrue(player.getHeardSounds().size() >= 4);
        player.performCommand("music stop");
        assertEquals("§eSilence.", player.nextMessage());
        player.performCommand("music joy");
        player.nextMessage();
        server.getScheduler().performTicks(6 * 40);
        player.performCommand("music stop");
        assertEquals("§cNothing is playing.", player.nextMessage());
    }
}
