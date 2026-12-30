package com.leontab.loginstreak;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginStreakPluginTest {

    private ServerMock server;
    private LoginStreakPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LoginStreakPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void aMissedDayStartsAgain() {
        PlayerMock other = new PlayerMock(server, "Other");
        assertEquals(1, plugin.count(other, 100));
        assertEquals(0, plugin.count(other, 100));
        assertEquals(2, plugin.count(other, 101));
        assertEquals(3, plugin.count(other, 102));
        assertEquals(1, plugin.count(other, 104));
    }

    @Test
    void theLastRewardRepeats() {
        assertEquals(Material.DIAMOND, plugin.rewardFor(7).getType());
        assertNull(plugin.rewardFor(4));
        assertEquals(Material.NETHERITE_SCRAP, plugin.rewardFor(31).getType());
        assertTrue(player.getInventory().contains(Material.BREAD, 5));
    }
}
