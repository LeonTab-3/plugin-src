package com.leontab.altlimit;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.junit.jupiter.api.Assertions.*;

class AltLimitPluginTest {

    private ServerMock server;
    private AltLimitPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(AltLimitPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "altlimit.see", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean join(String name, int lastNumber) throws UnknownHostException {
        return plugin.mayJoin(name, InetAddress.getByAddress(new byte[]{10, 0, 0, (byte) lastNumber}));
    }

    @Test
    void onlySomeAccountsFitOnOneConnection() throws UnknownHostException {
        assertTrue(join("One", 1));
        assertTrue(join("Two", 1));
        assertTrue(join("Three", 1));
        assertFalse(join("Four", 1));
        assertTrue(join("Four", 2));
        assertTrue(join("one", 1));
    }

    @Test
    void theTeamSeesOtherAccounts() throws UnknownHostException {
        join("One", 1);
        join("Two", 1);
        player.performCommand("alts one");
        assertTrue(player.nextMessage().contains("Two"));
        player.performCommand("alts Nobody");
        assertEquals("§eNo other accounts of Nobody are known.", player.nextMessage());
    }
}
