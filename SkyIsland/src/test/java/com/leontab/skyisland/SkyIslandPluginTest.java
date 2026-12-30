package com.leontab.skyisland;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SkyIslandPluginTest {

    private ServerMock server;
    private SkyIslandPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SkyIslandPlugin.class);
        player = server.addPlayer("Player");
        plugin.getConfig().set("world", player.getWorld().getName());
        plugin.getConfig().set("height", 100);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void everybodyGetsAnOwnPlace() {
        player.performCommand("island");
        assertEquals("§aYour island is ready!", player.nextMessage());
        Location own = player.getLocation();
        assertEquals(20_000, own.getBlockX());
        assertEquals(Material.GRASS_BLOCK, own.clone().subtract(0, 1, 0).getBlock().getType());
        PlayerMock other = server.addPlayer("Other");
        other.performCommand("island visit Player");
        assertEquals(own.getBlockX(), other.getLocation().getBlockX());
        other.performCommand("island");
        assertEquals(20_200, other.getLocation().getBlockX());
        player.performCommand("island");
        assertNull(player.nextMessage());
        assertEquals(own.getBlockX(), player.getLocation().getBlockX());
    }

    @Test
    void rowsHaveAHundredIslands() {
        Location place = plugin.placeOf(player.getWorld(), 201);
        assertEquals(20_200, place.getBlockX());
        assertEquals(20_400, place.getBlockZ());
    }
}
