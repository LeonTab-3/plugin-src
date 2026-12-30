package com.leontab.pvprating;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PvpRatingPluginTest {

    private ServerMock server;
    private PvpRatingPlugin plugin;
    private PlayerMock player;
    private PlayerMock enemy;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(PvpRatingPlugin.class);
        player = server.addPlayer("Player");
        enemy = server.addPlayer("Enemy");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void strongEnemiesCountMore() {
        assertEquals(16, PvpRatingPlugin.change(1000, 1000, 32));
        assertEquals(29, PvpRatingPlugin.change(1000, 1400, 32));
        assertEquals(3, PvpRatingPlugin.change(1400, 1000, 32));
        assertEquals(1, PvpRatingPlugin.change(3000, 100, 32));
    }

    @Test
    void aKillMovesBoth() {
        enemy.setKiller(player);
        enemy.setHealth(0);
        assertEquals("§aYour rating: 1016 (+16)", player.nextMessage());
        assertEquals(984, plugin.rating(enemy));
        player.performCommand("rating top");
        assertEquals("§6The best fighters:", player.nextMessage());
        assertEquals("§e1. Player: 1016", player.nextMessage());
        enemy.respawn();
        enemy.setKiller(player);
        enemy.setHealth(0); // Too soon
        assertEquals(1016, plugin.rating(player));
    }
}
