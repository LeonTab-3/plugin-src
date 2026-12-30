package com.leontab.commandplanner;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandPlannerPluginTest {

    private ServerMock server;
    private CommandPlannerPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(CommandPlannerPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void linesAreRead() {
        assertEquals(new CommandPlannerPlugin.Plan(425, 0, "say Hi all"),
                CommandPlannerPlugin.parse("07:05 /say Hi all"));
        assertEquals(new CommandPlannerPlugin.Plan(-1, 30, "save-all"), CommandPlannerPlugin.parse("30m save-all"));
        assertNull(CommandPlannerPlugin.parse("25:00 say Hi"));
        assertNull(CommandPlannerPlugin.parse("0m say Hi"));
        assertNull(CommandPlannerPlugin.parse("18:00"));
    }

    @Test
    void commandsAreDue() {
        assertEquals(1, plugin.due(18 * 60, 1).size());
        assertEquals(1, plugin.due(5, 240).size());
        assertEquals(2, plugin.due(18 * 60, 120).size());
        assertEquals(0, plugin.due(5, 121).size());
        assertNull(player.nextMessage());
    }
}
