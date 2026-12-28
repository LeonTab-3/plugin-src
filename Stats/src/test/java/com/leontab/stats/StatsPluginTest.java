package com.leontab.stats;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockBreakEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StatsPluginTest {

    private ServerMock server;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(StatsPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private static String line(PlayerMock viewer, int slot) {
        return viewer.getOpenInventory().getTopInventory().getItem(slot).getItemMeta().getDisplayName();
    }

    @Test
    void theMenuShowsTheNumbers() {
        alice.setStatistic(Statistic.PLAYER_KILLS, 5);
        alice.setStatistic(Statistic.DEATHS, 2);
        alice.setStatistic(Statistic.WALK_ONE_CM, 12345);
        alice.setStatistic(Statistic.PLAY_ONE_MINUTE, 20 * 60 * 60);
        Block block = alice.getWorld().getBlockAt(0, 50, 0);
        block.setType(Material.STONE);
        server.getPluginManager().callEvent(new BlockBreakEvent(block, alice));

        bob.performCommand("stats Alice");
        assertEquals("§ePlayer kills: §f5", line(bob, 0));
        assertEquals("§eKills per death: §f2.50", line(bob, 2));
        assertEquals("§eBlocks broken: §f1", line(bob, 4));
        assertEquals("§eWalked: §f123 blocks", line(bob, 6));
        assertEquals("§ePlayed: §f1 hour", line(bob, 7));
    }

    @Test
    void itemsCannotBeTaken() {
        alice.performCommand("stats");
        assertEquals("§eDeaths: §f0", line(alice, 1));
        assertTrue(alice.simulateInventoryClick(0).isCancelled());
    }
}
