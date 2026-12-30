package com.leontab.jockeys;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Skeleton;
import org.bukkit.entity.Spider;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JockeysPluginTest {

    private ServerMock server;
    private JockeysPlugin plugin;
    private PlayerMock player;
    private Spider spider;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(JockeysPlugin.class);
        player = server.addPlayer("Player");
        spider = player.getWorld().spawn(player.getLocation(), Spider.class);
        plugin.getConfig().set("spiders", 100);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void spawn(CreatureSpawnEvent.SpawnReason reason) {
        server.getPluginManager().callEvent(new CreatureSpawnEvent(spider, reason));
    }

    @Test
    void aSkeletonRides() {
        spawn(CreatureSpawnEvent.SpawnReason.NATURAL);
        assertEquals(1, spider.getPassengers().size());
        assertTrue(spider.getPassengers().get(0) instanceof Skeleton);
    }

    @Test
    void spawnersStayTheSame() {
        spawn(CreatureSpawnEvent.SpawnReason.SPAWNER);
        assertTrue(spider.getPassengers().isEmpty());
        plugin.getConfig().set("spiders", 0);
        spawn(CreatureSpawnEvent.SpawnReason.NATURAL);
        assertTrue(spider.getPassengers().isEmpty());
    }
}
