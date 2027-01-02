package com.leontab.longdays;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LongDaysPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(LongDaysPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void longDaysAreSlow() {
        assertEquals(0.5, LongDaysPlugin.speedOf(20));
        assertEquals(1, LongDaysPlugin.speedOf(10));
        assertEquals(2, LongDaysPlugin.speedOf(5));
    }

    @Test
    void theTimeMovesSlower() {
        World world = player.getWorld();
        world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, true);
        world.setFullTime(1000);
        double sum = 0;
        for (int i = 0; i < 100; i++) {
            sum += LongDaysPlugin.speedOf(20);
        }
        assertEquals(50, sum, 0.001);
    }

    @Test
    void onlyTheDifferenceIsAdded() {
        LongDaysPlugin plugin = (LongDaysPlugin) server.getPluginManager().getPlugin("LongDays");
        World world = player.getWorld();
        world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, true);
        world.setFullTime(1000);
        for (int i = 0; i < 100; i++) {
            plugin.tick();
            world.setFullTime(world.getFullTime() + 1); // What the server does itself
        }
        assertEquals(1050, world.getFullTime(), 1);
        assertEquals(true, world.getGameRuleValue(GameRule.DO_DAYLIGHT_CYCLE));
    }
}
