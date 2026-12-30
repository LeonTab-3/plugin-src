package com.leontab.killeffects;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KillEffectsPluginTest {

    private ServerMock server;
    private KillEffectsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(KillEffectsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theGoldDisappears() {
        player.performCommand("killeffect");
        player.simulateInventoryClick(4);
        assertEquals("§aYour effect: Gold rain", player.nextMessage());
        plugin.show(player.getLocation(), 4);
        assertEquals(20, player.getWorld().getEntitiesByClass(Item.class).size());
        server.getScheduler().performTicks(40);
        assertTrue(player.getWorld().getEntitiesByClass(Item.class).stream().allMatch(Entity::isDead));
    }

    @Test
    void theOtherEffectsWork() {
        for (int effect : new int[]{2, 3, 5, 6}) {
            plugin.show(player.getLocation(), effect);
        }
        assertFalse(player.getHeardSounds().isEmpty());
    }

    @Test
    void nothingHappensWithoutAChoice() {
        plugin.show(player.getLocation(), 0);
        assertEquals(0, player.getWorld().getEntitiesByClass(Item.class).size());
    }
}
