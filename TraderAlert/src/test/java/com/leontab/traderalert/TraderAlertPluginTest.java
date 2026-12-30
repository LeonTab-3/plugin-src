package com.leontab.traderalert;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Cow;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TraderAlertPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(TraderAlertPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void withoutATraderItSaysSo() {
        player.performCommand("trader");
        assertEquals("§eThere is no wandering trader near you.", player.nextMessage());
    }

    @Test
    void otherMobsDoNotMatter() {
        player.getWorld().spawn(player.getLocation(), Cow.class);
        assertNull(player.nextMessage());
    }
}
