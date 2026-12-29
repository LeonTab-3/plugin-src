package com.leontab.dailyreward;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class DailyRewardPluginTest {

    private DailyRewardPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        plugin = MockBukkit.load(DailyRewardPlugin.class);
        goToDay(1);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void goToDay(int day) {
        plugin.clock = Clock.fixed(Instant.parse("2026-01-01T12:00:00Z").plusSeconds((day - 1) * 86_400L), ZoneOffset.UTC);
    }

    @Test
    void rewardCanBeClaimedOncePerDay() {
        assertTrue(plugin.claim(player));
        assertFalse(plugin.claim(player));
        assertTrue(player.getInventory().contains(Material.IRON_INGOT, 8));
        assertEquals(0, plugin.currentDay(player));
    }

    @Test
    void sevenDaysInARowThenItStartsAgain() {
        for (int day = 1; day <= 7; day++) {
            goToDay(day);
            assertEquals(day - 1, plugin.currentDay(player));
            assertTrue(plugin.claim(player));
        }
        assertTrue(player.getInventory().contains(Material.NETHERITE_INGOT));
        goToDay(8);
        assertEquals(0, plugin.currentDay(player));
    }

    @Test
    void missedDayStartsAgain() {
        plugin.claim(player);
        goToDay(2);
        plugin.claim(player);
        goToDay(4);
        assertEquals(0, plugin.currentDay(player));
    }

    @Test
    void clickingTodaysItemClaimsIt() {
        player.performCommand("daily");
        player.simulateInventoryClick(DailyRewardPlugin.FIRST_SLOT + 1);
        assertTrue(plugin.canClaim(player));
        player.simulateInventoryClick(DailyRewardPlugin.FIRST_SLOT);
        assertFalse(plugin.canClaim(player));
    }

    @Test
    void theMenuClosesWithThePlugin() {
        player.performCommand("daily");
        assertEquals(27, player.getOpenInventory().getTopInventory().getSize());
        plugin.onDisable();
        Inventory top = player.getOpenInventory().getTopInventory();
        assertTrue(top == null || top.getSize() != 27);
    }
}
