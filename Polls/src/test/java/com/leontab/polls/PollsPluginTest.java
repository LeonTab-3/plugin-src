package com.leontab.polls;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PollsPluginTest {

    private ServerMock server;
    private PlayerMock admin;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        PollsPlugin plugin = MockBukkit.load(PollsPlugin.class);
        admin = server.addPlayer("Admin");
        bob = server.addPlayer("Bob");
        admin.addAttachment(plugin, "polls.manage", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private static void forget(PlayerMock player) {
        while (player.nextMessage() != null) {
            // Only removes the old messages
        }
    }

    @Test
    void votesAreCounted() {
        admin.performCommand("poll create New map? / Yes / No");
        bob.performCommand("poll 2");
        bob.performCommand("poll 1");
        admin.performCommand("poll 1");
        forget(bob);
        bob.performCommand("poll");
        assertEquals("§6Poll: §fNew map?", bob.nextMessage());
        assertEquals("§e1. §fYes§7: 2 votes (100%)", bob.nextMessage());
        assertEquals("§e2. §fNo§7: 0 votes (0%)", bob.nextMessage());
    }

    @Test
    void endsByItself() {
        admin.performCommand("poll create New map? / Yes / No");
        server.getScheduler().performTicks(5 * 60 * 20 + 1);
        forget(bob);
        bob.performCommand("poll");
        assertEquals("§eThere is no poll right now.", bob.nextMessage());
    }

    @Test
    void onlyTheTeamStartsPolls() {
        bob.performCommand("poll create New map? / Yes / No");
        assertEquals("§cYou are not allowed to do this.", bob.nextMessage());
    }

    @Test
    void aPollNeedsTwoAnswers() {
        admin.performCommand("poll create New map? / Yes");
        forget(admin);
        admin.performCommand("poll 1");
        assertEquals("§cThere is no poll.", admin.nextMessage());
    }
}
