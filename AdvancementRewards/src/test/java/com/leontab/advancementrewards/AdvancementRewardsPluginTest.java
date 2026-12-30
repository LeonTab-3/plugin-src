package com.leontab.advancementrewards;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdvancementRewardsPluginTest {

    private ServerMock server;
    private AdvancementRewardsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(AdvancementRewardsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void hardAdvancementsPayMore() {
        assertEquals(1, plugin.rewardFor("TASK"));
        assertEquals(3, plugin.rewardFor("GOAL"));
        assertEquals(10, plugin.rewardFor("CHALLENGE"));
        assertEquals(0, plugin.rewardFor("SOMETHING"));
        assertNull(player.nextMessage());
    }
}
