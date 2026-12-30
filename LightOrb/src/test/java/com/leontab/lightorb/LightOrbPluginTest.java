package com.leontab.lightorb;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LightOrbPluginTest {

    private ServerMock server;
    private LightOrbPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LightOrbPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "lightorb.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theLightGoesOut() {
        Location place = new Location(player.getWorld(), 10, 4, 10);
        plugin.light(place);
        Block light = place.getBlock().getRelative(BlockFace.UP);
        assertEquals(Material.LIGHT, light.getType());
        server.getScheduler().performTicks(5 * 1200);
        assertEquals(Material.AIR, light.getType());
    }

    @Test
    void nothingStaysAfterAStop() {
        Location place = new Location(player.getWorld(), 10, 9, 10);
        plugin.light(place);
        server.getPluginManager().disablePlugin(plugin);
        assertEquals(Material.AIR, place.getBlock().getType());
    }
}
