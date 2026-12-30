package com.leontab.leashall;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LeashAllPluginTest {

    private ServerMock server;
    private LeashAllPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LeashAllPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void bossesRefuse() {
        Entity zombie = player.getWorld().spawnEntity(player.getLocation(), EntityType.ZOMBIE);
        assertTrue(plugin.canLeash(zombie));
        assertFalse(plugin.canLeash(player));
        plugin.getConfig().set("forbidden", List.of("zombie"));
        assertFalse(plugin.canLeash(zombie));
    }
}
