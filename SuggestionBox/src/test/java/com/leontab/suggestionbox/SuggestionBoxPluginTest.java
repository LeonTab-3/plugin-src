package com.leontab.suggestionbox;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SuggestionBoxPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        SuggestionBoxPlugin plugin = MockBukkit.load(SuggestionBoxPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "suggestionbox.manage", true);
        player.performCommand("suggest More cake");
        player.performCommand("suggest Less rain");
        player.nextMessage();
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String run(PlayerMock who, String command) {
        who.performCommand(command);
        return who.nextMessage();
    }

    @Test
    void votesChangeTheOrder() {
        PlayerMock other = server.addPlayer();
        assertEquals("§aYou voted for idea 2.", run(other, "suggestions vote 2"));
        run(player, "suggestions");
        assertEquals("§e#2 §a+1 §fLess rain", player.nextMessage());
        assertEquals("§e#1 §a+0 §fMore cake", player.nextMessage());
        assertEquals("§eYou took your vote back.", run(other, "suggestions vote 2"));
    }

    @Test
    void theTeamFinishesIdeas() {
        PlayerMock other = server.addPlayer();
        assertEquals("§cOnly the team can do this.", run(other, "suggestions done 1"));
        assertEquals("§aDone! An idea of Player: §fMore cake", run(player, "suggestions done 1"));
        assertEquals("§cThere is no idea with this number.", run(player, "suggestions vote 1"));
    }
}
