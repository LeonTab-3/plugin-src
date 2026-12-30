package com.leontab.votekick;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VoteKickPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock bad;
    private PlayerMock one;
    private PlayerMock two;
    private PlayerMock three;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        VoteKickPlugin plugin = MockBukkit.load(VoteKickPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "votekick.exempt", true);
        bad = server.addPlayer("Bad");
        one = server.addPlayer("One");
        two = server.addPlayer("Two");
        three = server.addPlayer("Three");
        server.getOnlinePlayers().forEach(all -> all.setOp(false));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void enoughVotesKick() {
        player.performCommand("votekick Bad He breaks everything");
        assertEquals("§6Player wants to kick Bad: He breaks everything", one.nextMessage());
        bad.performCommand("votekick no");
        one.performCommand("votekick yes");
        two.performCommand("votekick yes");
        assertTrue(bad.isOnline());
        three.performCommand("votekick yes");
        assertFalse(bad.isOnline());
    }

    @Test
    void theTeamStopsVotes() {
        three.setOp(true);
        player.performCommand("votekick Bad Because");
        assertEquals("§cA team member is online. Ask them for help.", player.nextMessage());
    }

    @Test
    void twoVotesAreTooFew() {
        player.performCommand("votekick Bad Because");
        one.performCommand("votekick yes");
        server.getScheduler().performTicks(45 * 20);
        assertTrue(bad.isOnline());
        player.performCommand("votekick yes");
        String last = null;
        for (String text = player.nextMessage(); text != null; text = player.nextMessage()) {
            last = text;
        }
        assertEquals("§cThere is no vote.", last);
    }
}
