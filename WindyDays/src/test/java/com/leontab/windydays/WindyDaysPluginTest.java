package com.leontab.windydays;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.WorldMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WindyDaysPluginTest {

    private ServerMock server;
    private WindyDaysPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(WindyDaysPlugin.class);
        player = server.addPlayer("Player");
        plugin.set(6, 5);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theWindBlowsToTheEast() {
        player.performCommand("wind");
        assertEquals("§bThe wind blows to the east. Strength: 5 of 5", player.nextMessage());
        assertEquals(0.02, plugin.force(player.getWorld()).getX(), 0.0001);
        assertEquals(0, plugin.force(player.getWorld()).getZ(), 0.0001);
        player.getWorld().setStorm(true);
        assertEquals(0.04, plugin.force(player.getWorld()).getX(), 0.0001);
    }

    @Test
    void theNetherIsCalm() {
        WorldMock nether = server.addSimpleWorld("nether");
        nether.setEnvironment(World.Environment.NETHER);
        assertEquals(0, plugin.force(nether).length());
        plugin.set(2, 0);
        player.performCommand("wind");
        assertEquals("§bThere is no wind.", player.nextMessage());
    }
}
