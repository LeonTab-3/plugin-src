package com.leontab.timelock;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimeLockPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        TimeLockPlugin plugin = MockBukkit.load(TimeLockPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "timelock.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theNightStays() {
        World world = player.getWorld();
        player.performCommand("timelock night");
        assertEquals(18_000, world.getTime());
        assertEquals(false, world.getGameRuleValue(GameRule.DO_DAYLIGHT_CYCLE));
        player.performCommand("timelock off");
        assertEquals(true, world.getGameRuleValue(GameRule.DO_DAYLIGHT_CYCLE));
    }

    @Test
    void theSunStays() {
        World world = player.getWorld();
        world.setStorm(true);
        player.performCommand("timelock SUN");
        assertFalse(world.hasStorm());
        assertEquals(false, world.getGameRuleValue(GameRule.DO_WEATHER_CYCLE));
        assertFalse(player.performCommand("timelock tomorrow"));
    }
}
