package com.leontab.diary;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DiaryPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(DiaryPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String diary(String text) {
        player.performCommand("diary " + text);
        return player.nextMessage();
    }

    @Test
    void entriesHavePages() {
        assertTrue(diary("").startsWith("§eYour diary is empty."));
        for (int i = 1; i <= 12; i++) {
            assertEquals("§aIt is in your diary.", diary("Day number " + i));
        }
        assertTrue(diary("2").endsWith("Day number 1"));
        assertTrue(player.nextMessage().endsWith("Day number 2"));
        assertNull(player.nextMessage());
        assertEquals("§eThere is no page 3.", diary("3"));
        assertEquals("§eThe last entry is gone.", diary("delete"));
        assertTrue(diary("").endsWith("Day number 2"));
    }

    @Test
    void otherPlayersSeeNothing() {
        diary("My secret");
        PlayerMock friend = server.addPlayer();
        friend.performCommand("diary");
        assertTrue(friend.nextMessage().startsWith("§eYour diary is empty."));
    }
}
