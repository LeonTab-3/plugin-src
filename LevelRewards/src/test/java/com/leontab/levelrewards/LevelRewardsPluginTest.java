package com.leontab.levelrewards;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerLevelChangeEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LevelRewardsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(LevelRewardsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void level(int from, int to) {
        server.getPluginManager().callEvent(new PlayerLevelChangeEvent(player, from, to));
    }

    @Test
    void everyRewardOnlyOnce() {
        level(0, 12);
        assertEquals("§6Level 5! You get 5 iron ingot.", player.nextMessage());
        assertEquals("§6Level 10! You get 5 gold ingot.", player.nextMessage());
        level(12, 0);
        level(0, 19);
        assertNull(player.nextMessage());
        level(19, 20);
        assertEquals("§6Level 20! You get 2 diamond.", player.nextMessage());
    }

    @Test
    void otherPlayersGetTheirOwnRewards() {
        level(0, 5);
        player.nextMessage();
        PlayerMock friend = server.addPlayer("Friend");
        server.getPluginManager().callEvent(new PlayerLevelChangeEvent(friend, 4, 5));
        assertEquals("§6Level 5! You get 5 iron ingot.", friend.nextMessage());
        assertTrue(friend.getInventory().contains(Material.IRON_INGOT, 5));
    }
}
