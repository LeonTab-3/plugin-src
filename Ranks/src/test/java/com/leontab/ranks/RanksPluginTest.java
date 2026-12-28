package com.leontab.ranks;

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

class RanksPluginTest {

    private static final int HOUR = 20 * 60 * 60;

    private ServerMock server;
    private RanksPlugin plugin;
    private PlayerMock admin;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(RanksPlugin.class);
        admin = server.addPlayer("Boss");
        admin.setOp(true);
        bob = server.addPlayer("Bob");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void play(int hours) {
        bob.setStatistic(Statistic.PLAY_ONE_MINUTE, hours * HOUR);
        server.getScheduler().performTicks(20 * 60);
    }

    @Test
    void ranksAreEarnedByPlaying() {
        assertEquals("Newbie", plugin.rankOf(bob));
        play(4);
        assertEquals("Newbie", plugin.rankOf(bob));
        play(5);
        assertEquals("Member", plugin.rankOf(bob));
        play(500);
        assertEquals("Legend", plugin.rankOf(bob));
    }

    @Test
    void specialRanksComeFirst() {
        admin.performCommand("rank set Bob vip");
        assertEquals("VIP", plugin.rankOf(bob));
        play(60);
        assertEquals("VIP", plugin.rankOf(bob));
        admin.performCommand("rank reset Bob");
        assertEquals("Veteran", plugin.rankOf(bob));
    }

    @Test
    void onlyOpsGiveRanks() {
        bob.performCommand("rank set Bob Admin");
        assertEquals("Newbie", plugin.rankOf(bob));
        admin.performCommand("rank set Bob King");
        assertEquals("Newbie", plugin.rankOf(bob));
    }

    @Test
    void theChatShowsTheRank() {
        AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(false, bob, "Hi", new HashSet<>());
        plugin.onChat(event);
        assertEquals("§7[§7Newbie§7] §r<Bob> Hi", String.format(event.getFormat(), "Bob", "Hi"));
    }
}
