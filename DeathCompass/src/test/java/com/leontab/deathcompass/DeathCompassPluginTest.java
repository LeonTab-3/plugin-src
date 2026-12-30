package com.leontab.deathcompass;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DeathCompassPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(DeathCompassPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theCompassLeadsBack() {
        Location place = new Location(player.getWorld(), 200, 30, -50);
        player.setLocation(place);
        player.setHealth(0);
        player.setLocation(place);
        PlayerRespawnEvent event = new PlayerRespawnEvent(player, new Location(player.getWorld(), 0, 5, 0), false);
        server.getPluginManager().callEvent(event);
        player.setHealth(20);
        player.setLocation(event.getRespawnLocation());
        server.getScheduler().performOneTick();
        assertTrue(player.getInventory().contains(Material.COMPASS));
        ItemStack compass = player.getInventory().getItem(player.getInventory().first(Material.COMPASS));
        assertEquals("§7200, 30, -50 in world", compass.getItemMeta().getLore().get(0));
        server.getScheduler().performTicks(40);
        assertTrue(player.getInventory().contains(Material.COMPASS));
        player.setLocation(place.clone().add(2, 0, 0));
        server.getScheduler().performTicks(20);
        assertFalse(player.getInventory().contains(Material.COMPASS));
    }
}
