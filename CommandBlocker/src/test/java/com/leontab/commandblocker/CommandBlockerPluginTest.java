package com.leontab.commandblocker;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommandBlockerPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        CommandBlockerPlugin plugin = MockBukkit.load(CommandBlockerPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean canUse(String command) {
        PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(player, command);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void commandsAreBlocked() {
        assertFalse(canUse("/plugins"));
        assertFalse(canUse("/BUKKIT:pl all"));
        assertTrue(canUse("/plot"));
        assertEquals("§cThis command does not exist.", player.nextMessage());
    }

    @Test
    void theListHidesThem() {
        List<String> commands = new ArrayList<>(List.of("home", "pl", "bukkit:version"));
        server.getPluginManager().callEvent(new PlayerCommandSendEvent(player, commands));
        assertEquals(List.of("home"), commands);
    }
}
