package com.leontab.starfall;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Item;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StarFallPluginTest {

    private ServerMock server;
    private StarFallPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(StarFallPlugin.class);
        player = server.addPlayer("Player");
        player.getWorld().loadChunk(0, 0);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyClearNights() {
        World world = player.getWorld();
        world.setTime(18_000);
        assertTrue(StarFallPlugin.isStarry(world));
        world.setStorm(true);
        assertFalse(StarFallPlugin.isStarry(world));
        world.setStorm(false);
        world.setTime(6000);
        assertFalse(StarFallPlugin.isStarry(world));
    }

    @Test
    void aStarBecomesAWish() {
        Item star = plugin.fall(new Location(player.getWorld(), 5, 0, 5));
        player.nextMessage();
        EntityPickupItemEvent event = new EntityPickupItemEvent(player, star, 0);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
        assertEquals("§eYour wish came true!", player.nextMessage());
        assertFalse(player.getInventory().isEmpty());
        assertFalse(player.getInventory().contains(Material.NETHER_STAR));
    }
}
