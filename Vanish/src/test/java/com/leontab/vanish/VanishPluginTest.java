package com.leontab.vanish;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VanishPluginTest {

    private ServerMock server;
    private VanishPlugin plugin;
    private PlayerMock admin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(VanishPlugin.class);
        admin = server.addPlayer("Admin");
        admin.setOp(true);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void vanishHidesAndShowsAgain() {
        admin.performCommand("vanish");
        assertFalse(player.canSee(admin));
        assertTrue(admin.hasMetadata("vanished"));
        admin.performCommand("vanish");
        assertTrue(player.canSee(admin));
        assertFalse(admin.hasMetadata("vanished"));
    }

    @Test
    void adminsSeeEachOther() {
        PlayerMock second = server.addPlayer("Second");
        second.setOp(true);
        admin.performCommand("vanish");
        assertTrue(second.canSee(admin));
    }

    @Test
    void newPlayersDoNotSeeVanishedOnes() {
        admin.performCommand("vanish");
        assertFalse(server.addPlayer("Late").canSee(admin));
    }

    @Test
    void normalPlayersCannotVanish() {
        player.performCommand("vanish");
        assertFalse(plugin.isVanished(player));
    }
}
