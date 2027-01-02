package com.leontab.barmessage;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BossBar;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BarMessagePluginTest {

    private ServerMock server;
    private BarMessagePlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BarMessagePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "barmessage.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theBarGetsShorter() {
        player.performCommand("bar 10 &cParty in ten seconds");
        assertEquals("§aEverybody sees it for 10 seconds.", player.nextMessage());
        BossBar bar = plugin.bar();
        assertEquals("§cParty in ten seconds", bar.getTitle());
        server.getScheduler().performTicks(100);
        assertEquals(0.5, bar.getProgress(), 0.001);
        PlayerMock friend = server.addPlayer();
        assertTrue(bar.getPlayers().contains(friend));
        server.getScheduler().performTicks(100);
        assertTrue(bar.getPlayers().isEmpty());
        player.performCommand("bar stop");
        assertEquals("§cThere is no bar.", player.nextMessage());
    }

    @Test
    void aNewBarReplacesTheOldOne() {
        plugin.getConfig().set("color", "banana");
        player.performCommand("bar 10 One");
        BossBar old = plugin.bar();
        assertEquals(BarColor.YELLOW, old.getColor());
        plugin.getConfig().set("color", "red");
        player.performCommand("bar 20 Two");
        assertTrue(old.getPlayers().isEmpty());
        assertEquals(BarColor.RED, plugin.bar().getColor());
        assertEquals(List.of(player), plugin.bar().getPlayers());
        assertFalse(player.performCommand("bar soon Party"));
    }
}
