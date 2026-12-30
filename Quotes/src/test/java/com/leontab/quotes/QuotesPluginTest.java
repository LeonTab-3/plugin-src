package com.leontab.quotes;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class QuotesPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(QuotesPlugin.class);
        player = server.addPlayer("Player");
        friend = server.addPlayer("Buddy");
        server.getPluginManager().callEvent(new AsyncPlayerChatEvent(false, friend, "I love lava", new HashSet<>()));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void messagesAreSaved() {
        player.performCommand("quote");
        assertEquals("§eThere is no quote yet.", player.nextMessage());
        player.performCommand("quote save buddy");
        assertEquals("§bSaved forever: §fBuddy: I love lava", player.nextMessage());
        player.performCommand("quote save buddy");
        assertEquals("§eThis quote is already saved.", player.nextMessage());
        player.performCommand("quote BUDDY");
        assertEquals("§fBuddy: I love lava", player.nextMessage());
        player.performCommand("quote bud");
        assertEquals("§eThere is no quote yet.", player.nextMessage());
    }

    @Test
    void nobodySavesTheOwnWords() {
        friend.performCommand("quote save Buddy");
        assertEquals("§cSomebody else has to find you funny.", friend.nextMessage());
    }
}
