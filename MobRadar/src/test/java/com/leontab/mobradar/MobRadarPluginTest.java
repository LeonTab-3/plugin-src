package com.leontab.mobradar;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MobRadarPluginTest {

    private ServerMock server;
    private MobRadarPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MobRadarPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "mobradar.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theClosestMonsterIsShown() {
        player.setLocation(new Location(player.getWorld(), 0, 30, 0));
        assertTrue(plugin.scan(player).contains("No monsters"));
        player.getWorld().spawnEntity(new Location(player.getWorld(), 3, 30, 0), EntityType.COW);
        player.getWorld().spawnEntity(new Location(player.getWorld(), 30, 30, 0), EntityType.SKELETON);
        player.getWorld().spawnEntity(new Location(player.getWorld(), 0, 20, 0), EntityType.ZOMBIE);
        assertEquals("§c2 monsters, closest: zombie, 10 blocks below you", plugin.scan(player));
    }

    @Test
    void farMonstersAreNotShown() {
        player.setLocation(new Location(player.getWorld(), 0, 30, 0));
        player.getWorld().spawnEntity(new Location(player.getWorld(), 60, 30, 0), EntityType.ZOMBIE);
        assertTrue(plugin.scan(player).contains("No monsters within 40 blocks"));
        player.getWorld().spawnEntity(new Location(player.getWorld(), 0, 39, 0), EntityType.ZOMBIE);
        assertEquals("§c1 monsters, closest: zombie, 9 blocks above you", plugin.scan(player));
    }
}
