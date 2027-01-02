package com.leontab.news;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.PlayerJoinEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NewsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        NewsPlugin plugin = MockBukkit.load(NewsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "news.write", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void everybodySeesNewsOnce() {
        player.performCommand("news add &aA new arena");
        assertEquals("§6News: §aA new arena", player.nextMessage());
        server.getPluginManager().callEvent(new PlayerJoinEvent(player, ""));
        assertNull(player.nextMessage());
        PlayerMock other = server.addPlayer();
        assertEquals("§6New since your last visit:", other.nextMessage());
        assertEquals("§e- §aA new arena", other.nextMessage());
        server.getPluginManager().callEvent(new PlayerJoinEvent(other, ""));
        assertNull(other.nextMessage());
        other.performCommand("news add I am the boss");
        assertEquals("§cOnly the team writes news.", other.nextMessage());
    }

    @Test
    void onlyTheLastNewsAreShown() {
        player.performCommand("news");
        assertEquals("§6There are no news.", player.nextMessage());
        for (int i = 1; i <= 7; i++) {
            player.performCommand("news add Number " + i);
            player.nextMessage();
        }
        player.performCommand("news");
        assertEquals("§6News:", player.nextMessage());
        for (int i = 3; i <= 7; i++) {
            assertEquals("§e- §fNumber " + i, player.nextMessage());
        }
        assertNull(player.nextMessage());
    }
}
