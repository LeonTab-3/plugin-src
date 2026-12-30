package com.leontab.fastmodes;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FastModesPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        FastModesPlugin plugin = MockBukkit.load(FastModesPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "fastmodes.gamemode", true);
        player.addAttachment(plugin, "fastmodes.speed", true);
        player.addAttachment(plugin, "fastmodes.god", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void modesAreShort() {
        player.performCommand("gm c");
        assertEquals(GameMode.CREATIVE, player.getGameMode());
        PlayerMock other = server.addPlayer("Other");
        player.performCommand("gm 2 Other");
        assertEquals(GameMode.ADVENTURE, other.getGameMode());
        player.nextMessage();
        assertEquals("§aOther is in adventure mode now.", player.nextMessage());
    }

    @Test
    void speedHasSteps() {
        assertEquals(0.2f, FastModesPlugin.speed(1, 0.2f), 0.001);
        assertEquals(1f, FastModesPlugin.speed(10, 0.2f), 0.001);
        player.performCommand("speed 9");
        assertEquals(0.911f, player.getWalkSpeed(), 0.001);
        player.performCommand("god on");
        assertTrue(player.isInvulnerable());
    }
}
