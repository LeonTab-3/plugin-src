package com.leontab.soundboard;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SoundBoardPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;
    private Board board;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        SoundBoardPlugin plugin = MockBukkit.load(SoundBoardPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "soundboard.use", true);
        other = server.addPlayer("Other");
        player.performCommand("soundboard");
        board = (Board) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void everybodyAroundHearsIt() {
        PlayerMock far = server.addPlayer("Far");
        far.setLocation(player.getLocation().add(100, 0, 0));
        board.click(player, 0, false);
        assertEquals(1, player.getHeardSounds().size());
        assertEquals(1, other.getHeardSounds().size());
        assertEquals(0, far.getHeardSounds().size());
    }

    @Test
    void notTooOften() {
        board.click(player, 0, false);
        board.click(player, 1, false);
        assertEquals(1, other.getHeardSounds().size());
        assertEquals("§cWait 1 more seconds.", player.nextMessage());
    }
}
