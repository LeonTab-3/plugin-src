package com.leontab.sidebar;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Statistic;
import org.bukkit.scoreboard.DisplaySlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SidebarPluginTest {

    private ServerMock server;
    private SidebarPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SidebarPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void numbersAreUpdated() {
        assertEquals(5, plugin.linesOf(player).size());
        assertEquals("§eKills: §f0", plugin.linesOf(player).get(2));
        assertNotNull(player.getScoreboard().getObjective(DisplaySlot.SIDEBAR));
        player.setStatistic(Statistic.PLAYER_KILLS, 3);
        server.addPlayer("Other");
        server.getScheduler().performTicks(20);
        assertEquals("§eKills: §f3", plugin.linesOf(player).get(2));
        assertEquals("§eOnline: §f2", plugin.linesOf(player).get(1));
    }

    @Test
    void linesKeepTheirOrder() {
        var objective = player.getScoreboard().getObjective(DisplaySlot.SIDEBAR);
        int above = objective.getScore(plugin.linesOf(player).get(1)).getScore();
        int below = objective.getScore(plugin.linesOf(player).get(2)).getScore();
        assertEquals(above - 1, below);
    }

    @Test
    void playersCanHideIt() {
        player.performCommand("sidebar");
        assertTrue(plugin.linesOf(player).isEmpty());
        assertEquals(server.getScoreboardManager().getMainScoreboard(), player.getScoreboard());
        player.performCommand("sidebar");
        assertEquals(5, plugin.linesOf(player).size());
    }
}
