package com.leontab.localchat;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class LocalChatPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(LocalChatPlugin.class);
        player = server.addPlayer("Player");
        friend = server.addPlayer("Friend");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private int recipients() {
        AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(false, player, "Hi",
                new HashSet<>(server.getOnlinePlayers()));
        server.getPluginManager().callEvent(event);
        return event.getRecipients().size();
    }

    @Test
    void farPlayersHearNothing() {
        friend.teleport(player.getLocation().add(99, 0, 0));
        assertEquals(2, recipients());
        friend.teleport(player.getLocation().add(101, 0, 0));
        assertEquals(1, recipients());
        assertTrue(player.nextMessage().startsWith("§7Nobody is near enough"));
    }

    @Test
    void everybodyHearsAShout() {
        player.setGameMode(GameMode.SURVIVAL);
        player.setFoodLevel(1);
        player.performCommand("shout Come here");
        assertEquals("§6Player shouts: §fCome here", friend.nextMessage());
        player.performCommand("shout Come here");
        player.nextMessage();
        assertEquals("§cYou are too hungry to shout.", player.nextMessage());
    }
}
