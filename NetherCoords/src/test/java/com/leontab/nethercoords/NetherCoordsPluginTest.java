package com.leontab.nethercoords;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.WorldMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NetherCoordsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(NetherCoordsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theOverworldIsEightTimesBigger() {
        player.performCommand("nethercoords 800 -9");
        assertEquals("§e800, -9§7 is in the Nether at §a100, -2", player.nextMessage());
        player.setLocation(new Location(player.getWorld(), 17.9, 5, -0.5));
        player.performCommand("nethercoords");
        assertEquals("§e17, -1§7 is in the Nether at §a2, -1", player.nextMessage());
    }

    @Test
    void theNetherIsSmaller() {
        WorldMock nether = server.addSimpleWorld("nether");
        nether.setEnvironment(World.Environment.NETHER);
        player.setLocation(new Location(nether, 10, 5, -3));
        player.performCommand("nethercoords");
        assertEquals("§e10, -3§7 is in the overworld at §a80, -24", player.nextMessage());
    }
}
