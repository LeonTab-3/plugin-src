package com.leontab.entitycounter;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EntityCounterPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        EntityCounterPlugin plugin = MockBukkit.load(EntityCounterPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "entitycounter.use", true);
        for (int i = 0; i < 4; i++) {
            player.getWorld().spawnEntity(new Location(player.getWorld(), 100, 5, 100), EntityType.COW);
        }
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void cowsAreCounted() {
        player.performCommand("entities cow");
        assertEquals("§64 cow in " + player.getWorld().getName(), player.nextMessage());
        assertEquals("§6The fullest places:", player.nextMessage());
        assertEquals("§ex 104, z 104: §f4", player.nextMessage());
        player.performCommand("entities pig");
        assertEquals("§60 pig in " + player.getWorld().getName(), player.nextMessage());
        assertNull(player.nextMessage());
        player.performCommand("entities");
        player.nextMessage();
        assertEquals("§ecow: §f4", player.nextMessage());
    }

    @Test
    void theFullestPlaceIsFirst() {
        for (int i = 0; i < 6; i++) {
            player.getWorld().spawnEntity(new Location(player.getWorld(), -100, 5, 20), EntityType.COW);
        }
        player.performCommand("entities COW");
        player.nextMessage();
        player.nextMessage();
        assertEquals("§ex -104, z 24: §f6", player.nextMessage());
        assertEquals("§ex 104, z 104: §f4", player.nextMessage());
        assertNull(player.nextMessage());
    }
}
