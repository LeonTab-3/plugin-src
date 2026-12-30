package com.leontab.mobarmor;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MobArmorPluginTest {

    private ServerMock server;
    private MobArmorPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MobArmorPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void rareMaterialsAreRare() {
        int leather = 0;
        int diamond = 0;
        for (int i = 0; i < 10_000; i++) {
            String material = plugin.chooseMaterial();
            leather += material.equals("LEATHER") ? 1 : 0;
            diamond += material.equals("DIAMOND") ? 1 : 0;
        }
        assertTrue(leather > 3500 && leather < 4500);
        assertTrue(diamond > 300 && diamond < 700);
    }
}
