package com.leontab.tabdesign;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TabDesignPluginTest {

    private ServerMock server;
    private TabDesignPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(TabDesignPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void timesAreRight() {
        assertEquals("06:00", TabDesignPlugin.clock(0));
        assertEquals("12:30", TabDesignPlugin.clock(6500));
        assertEquals("00:00", TabDesignPlugin.clock(18_000));
    }

    @Test
    void theNameIsFilledIn() {
        assertEquals("§b§lMy Server\n§7Hello Player!", plugin.textFor(player, "header"));
    }
}
