package com.leontab.helpop;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HelpOpPluginTest {

    private ServerMock server;
    private HelpOpPlugin plugin;
    private PlayerMock player;
    private PlayerMock newbie;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(HelpOpPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "helpop.ask", true);
        player.addAttachment(plugin, "helpop.answer", true);
        newbie = server.addPlayer("Newbie");
        newbie.addAttachment(plugin, "helpop.ask", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyTheTeamSeesQuestions() {
        PlayerMock other = server.addPlayer("Other");
        newbie.performCommand("helpop How do I claim land?");
        assertEquals("§6[Question] §eNewbie: §fHow do I claim land?", player.nextMessage());
        assertEquals("§aThe team has your question.", newbie.nextMessage());
        assertNull(other.nextMessage());
        player.performCommand("answer newbie Use a golden shovel");
        assertEquals("§6[Answer] §ePlayer: §fUse a golden shovel", newbie.nextMessage());
        player.nextMessage();
        player.performCommand("answer newbie Again");
        assertEquals("§cnewbie has no open question.", player.nextMessage());
    }

    @Test
    void askingTooOftenDoesNotWork() {
        newbie.performCommand("helpop One?");
        newbie.nextMessage();
        newbie.performCommand("helpop Two?");
        assertTrue(newbie.nextMessage().startsWith("§cYou can ask again"));
    }
}
