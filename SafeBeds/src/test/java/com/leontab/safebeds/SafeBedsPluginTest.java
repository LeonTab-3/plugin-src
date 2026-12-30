package com.leontab.safebeds;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.WorldMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SafeBedsPluginTest {

    private ServerMock server;
    private SafeBedsPlugin plugin;
    private PlayerMock player;
    private World nether;
    private Block bed;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SafeBedsPlugin.class);
        player = server.addPlayer("Player");
        nether = new WorldMock(Material.NETHERRACK, 5);
        bed = nether.getBlockAt(10, 6, 10);
        bed.setType(Material.RED_BED);
        player.teleport(new Location(nether, 11.5, 6, 10.5));
        plugin.remember(player, bed);
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theBedIsTheNewStart() {
        assertEquals(new Location(nether, 11.5, 6, 10.5), plugin.placeFor(player, nether));
        assertNull(plugin.placeFor(player, new WorldMock()));
        bed.setType(Material.AIR);
        assertNull(plugin.placeFor(player, nether));
        assertEquals("§cYour bed is gone.", player.nextMessage());
        assertNull(plugin.placeFor(player, nether));
        assertNull(player.nextMessage());
    }
}
