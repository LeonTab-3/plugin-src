package com.leontab.wouldyourather;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WouldYouRatherPluginTest {

    private ServerMock server;
    private WouldYouRatherPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(WouldYouRatherPlugin.class);
        player = server.addPlayer("Player");
        friend = server.addPlayer("Friend");
        plugin.ask("swim | fly");
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void votesAreCounted() {
        player.performCommand("choose 1");
        assertEquals("§aYou would rather swim.", player.nextMessage());
        player.performCommand("choose 2");
        player.nextMessage();
        server.getScheduler().performTicks(600);
        assertEquals("§bswim: 0%§6, §dfly: 100%", player.nextMessage());
        player.performCommand("choose 1");
        assertEquals("§cThere is no question.", player.nextMessage());
    }

    @Test
    void onlyOneQuestionAtATime() {
        player.performCommand("wouldyourather");
        assertEquals("§cFirst answer the last question.", player.nextMessage());
        server.getScheduler().performTicks(600);
        assertEquals("§eNobody could decide.", player.nextMessage());
    }
}
