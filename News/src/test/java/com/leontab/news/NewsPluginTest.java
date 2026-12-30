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
        assertEquals("§6News: §f§aA new arena", player.nextMessage());
        server.getPluginManager().callEvent(new PlayerJoinEvent(player, ""));
        assertNull(player.nextMessage());
        PlayerMock other = server.addPlayer();
        assertEquals("§6New since your last visit:", other.nextMessage());
        assertEquals("§e- §f§aA new arena", other.nextMessage());
        server.getPluginManager().callEvent(new PlayerJoinEvent(other, ""));
        assertNull(other.nextMessage());
        other.performCommand("news add I am the boss");
        assertEquals("§cOnly the team writes news.", other.nextMessage());
    }
}
