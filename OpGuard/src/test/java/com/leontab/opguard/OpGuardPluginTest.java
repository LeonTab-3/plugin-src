package com.leontab.opguard;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OpGuardPluginTest {

    private ServerMock server;
    private OpGuardPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(OpGuardPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "opguard.see", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void itIsOffUntilTheListIsReady() {
        player.setOp(true);
        server.getScheduler().performTicks(40);
        assertTrue(player.isOp());
        player.performCommand("opguard");
        assertTrue(player.nextMessage().contains("off"));
    }

    @Test
    void strangersLoseIt() {
        plugin.getConfig().set("enabled", true);
        plugin.onEnable();
        PlayerMock boss = server.addPlayer("leontabasco");
        boss.setOp(true);
        player.setOp(true);
        server.getScheduler().performTicks(20);
        assertTrue(boss.isOp());
        assertFalse(player.isOp());
    }
}
