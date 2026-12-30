package com.leontab.eightball;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EightBallPluginTest {

    private ServerMock server;
    private EightBallPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(EightBallPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theAnswerStays() {
        assertEquals(plugin.answer("Do I win?", 5), plugin.answer("do i WIN", 5));
        Set<String> answers = new HashSet<>();
        for (long day = 0; day < 100; day++) {
            answers.add(plugin.answer("Do I win?", day));
        }
        assertEquals(10, answers.size());
    }

    @Test
    void everybodySeesIt() {
        PlayerMock other = server.addPlayer();
        player.performCommand("8ball Will it rain?");
        assertEquals("§7Player asks: Will it rain?", other.nextMessage());
        assertTrue(other.nextMessage().startsWith("§5Magic ball: "));
    }
}
