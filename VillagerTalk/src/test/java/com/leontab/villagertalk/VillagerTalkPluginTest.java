package com.leontab.villagertalk;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VillagerTalkPluginTest {

    private ServerMock server;
    private VillagerTalkPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(VillagerTalkPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theTimeMakesTheTopic() {
        World world = player.getWorld();
        world.setTime(1000);
        world.setStorm(false);
        assertEquals("day", VillagerTalkPlugin.topic(world));
        world.setStorm(true);
        assertEquals("rain", VillagerTalkPlugin.topic(world));
        world.setTime(18_000);
        assertEquals("night", VillagerTalkPlugin.topic(world));
    }

    @Test
    void theyKnowTheName() {
        plugin.getConfig().set("day", List.of("Hello {name}!"));
        plugin.say(player, player, "day");
        assertTrue(player.nextMessage().endsWith("§f: Hello Player!"));
        plugin.getConfig().set("rain", List.of());
        plugin.say(player, player, "rain");
        assertNull(player.nextMessage());
    }
}
