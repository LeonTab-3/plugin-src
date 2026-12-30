package com.leontab.reactiontest;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReactionTestPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Lights lights;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ReactionTestPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("reaction");
        lights = (Lights) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void tooEarlyDoesNotCount() {
        lights.click(player, 0, false);
        assertEquals("§cToo early!", player.nextMessage());
        server.getScheduler().performTicks(200);
        assertEquals(Material.YELLOW_CONCRETE, lights.getInventory().getItem(0).getType());
    }

    @Test
    void theTimeIsMeasured() {
        server.getScheduler().performTicks(140);
        assertEquals(Material.LIME_CONCRETE, lights.getInventory().getItem(5).getType());
        lights.click(player, 0, false);
        assertTrue(player.nextMessage().startsWith("§aYour time: "));
        assertTrue(player.nextMessage().contains("new record"));
    }
}
