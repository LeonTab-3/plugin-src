package com.leontab.badges;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Statistic;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class BadgesPluginTest {

    private ServerMock server;
    private BadgesPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BadgesPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String format() {
        AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(false, player, "Hi", new HashSet<>());
        event.setFormat("%s: %s");
        server.getPluginManager().callEvent(event);
        return event.getFormat();
    }

    private void click(int slot) {
        player.performCommand("badges");
        player.simulateInventoryClick(player.getOpenInventory(), slot);
    }

    @Test
    void onlyOwnBadgesCanBeWorn() {
        click(0);
        assertEquals("%s: %s", format());
        plugin.award(player, BadgesPlugin.Badge.MINER);
        assertEquals("§6New badge ⛏ Miner! Wear it with /badges.", player.nextMessage());
        plugin.award(player, BadgesPlugin.Badge.MINER);
        assertNull(player.nextMessage());
        click(0);
        assertEquals("§6⛏§r %s: %s", format());
        click(8);
        assertEquals("%s: %s", format());
    }

    @Test
    void statisticsAreChecked() {
        player.setStatistic(Statistic.DEATHS, 50);
        server.getScheduler().performTicks(600);
        assertTrue(plugin.has(player, BadgesPlugin.Badge.UNLUCKY));
        assertFalse(plugin.has(player, BadgesPlugin.Badge.HUNTER));
    }
}
