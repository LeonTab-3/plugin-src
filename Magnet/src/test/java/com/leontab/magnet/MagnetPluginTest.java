package com.leontab.magnet;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MagnetPluginTest {

    private ServerMock server;
    private MagnetPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MagnetPlugin.class);
        player = server.addPlayer("Player");
        player.setLocation(new Location(player.getWorld(), 0, 60, 0));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Item drop(double x) {
        Item item = player.getWorld().dropItem(new Location(player.getWorld(), x, 60, 0),
                new ItemStack(Material.DIAMOND));
        item.setPickupDelay(0);
        item.setVelocity(new Vector());
        return item;
    }

    private boolean isPulled(Item item) {
        item.setVelocity(new Vector());
        server.getScheduler().performTicks(5);
        return item.getVelocity().getX() < -0.4;
    }

    @Test
    void magnetPullsItemsInRange() {
        player.getInventory().setItemInOffHand(plugin.createMagnet());
        assertTrue(isPulled(drop(5)));
        assertFalse(isPulled(drop(20)));
    }

    @Test
    void nothingMovesWithoutAMagnet() {
        player.getInventory().setItemInMainHand(new ItemStack(Material.LODESTONE));
        assertFalse(isPulled(drop(5)));
    }

    @Test
    void thrownAndOwnedItemsStay() {
        player.getInventory().setItemInMainHand(plugin.createMagnet());
        Item thrown = drop(5);
        thrown.setPickupDelay(40);
        assertFalse(isPulled(thrown));
        Item owned = drop(5);
        owned.setOwner(UUID.randomUUID());
        assertFalse(isPulled(owned));
    }
}
