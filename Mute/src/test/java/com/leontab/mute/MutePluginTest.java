package com.leontab.mute;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class MutePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock loud;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MutePlugin plugin = MockBukkit.load(MutePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "mute.use", true);
        player.addAttachment(plugin, "mute.exempt", true);
        loud = server.addPlayer("Loud");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean canWrite(PlayerMock who) {
        AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(false, who, "hi", new HashSet<>());
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    private boolean canUse(String command) {
        PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(loud, command);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void mutedPlayersCannotWrite() {
        assertTrue(canWrite(loud));
        player.performCommand("mute Loud 10m");
        assertFalse(canWrite(loud));
        assertFalse(canUse("/minecraft:tell Player hi"));
        assertTrue(canUse("/home"));
        player.performCommand("unmute Loud");
        assertTrue(canWrite(loud));
    }

    @Test
    void theWholeChatCanBeQuiet() {
        player.performCommand("mutechat");
        assertFalse(canWrite(loud));
        assertTrue(canWrite(player));
        player.performCommand("mutechat");
        assertTrue(canWrite(loud));
    }

    @Test
    void theTeamCannotBeMuted() {
        player.performCommand("mute Player 10m");
        assertTrue(canWrite(player));
    }
}
