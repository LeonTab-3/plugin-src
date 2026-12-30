package com.leontab.tornado;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TornadoPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        TornadoPlugin plugin = MockBukkit.load(TornadoPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "tornado.start", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void thingsFlyAroundTheMiddle() {
        Vector force = TornadoPlugin.force(new Vector(0, 0, 0), new Vector(-5, 0, 0), 1);
        assertEquals(0.3, force.getX(), 0.001);
        assertEquals(0.6, force.getZ(), 0.001);
        assertEquals(0.45, force.getY(), 0.001);
        assertEquals(1, TornadoPlugin.force(new Vector(1, 9, 1), new Vector(1, 0, 1), 1).getY());
    }

    @Test
    void theTeamStopsIt() {
        player.performCommand("tornado stop");
        assertEquals("§cThere is no tornado.", player.nextMessage());
        player.performCommand("tornado");
        assertEquals("§cA tornado! Find a cave or run.", player.nextMessage());
        player.performCommand("tornado stop");
        assertEquals("§aThe air is calm again.", player.nextMessage());
    }
}
