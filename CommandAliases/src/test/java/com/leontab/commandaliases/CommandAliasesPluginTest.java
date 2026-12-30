package com.leontab.commandaliases;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommandAliasesPluginTest {

    private ServerMock server;
    private CommandAliasesPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(CommandAliasesPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void wordsAreFilledIn() {
        plugin.getConfig().set("aliases.kick2", List.of("kick {1} {all}", "say {2}"));
        plugin.onEnable();
        assertEquals(List.of("kick Bob Bob {1} now", "say {1}"), plugin.expand("kick2 Bob {1}  now"));
        assertEquals(List.of("kick", "say"), plugin.expand("KICK2").stream().map(String::trim).toList());
        assertEquals(List.of("time set day"), plugin.expand("day"));
        assertNull(plugin.expand("daylight"));
        assertNull(player.nextMessage());
    }
}
