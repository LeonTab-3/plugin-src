package com.leontab.dropparty;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DropPartyPluginTest {

    private ServerMock server;
    private DropPartyPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DropPartyPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "dropparty.manage", true);
        player.setLocation(new Location(player.getWorld(), 0, 60, 0));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void waitSeconds(int seconds) {
        server.getScheduler().performTicks(seconds * 20L);
    }

    private List<Item> items() {
        return player.getWorld().getEntities().stream().filter(Item.class::isInstance).map(Item.class::cast).toList();
    }

    @Test
    void itemsFallAfterTheCountdown() {
        player.performCommand("dropparty start");
        waitSeconds(10);
        assertEquals(0, items().size());
        waitSeconds(30);
        assertEquals(90, items().size());
        assertFalse(plugin.isRunning());
        for (Item item : items()) {
            assertTrue(Math.hypot(item.getLocation().getX(), item.getLocation().getZ()) <= 6);
            assertEquals(66, item.getLocation().getY());
        }
    }

    @Test
    void ceilingsAreRespected() {
        for (int x = -7; x <= 7; x++) {
            for (int z = -7; z <= 7; z++) {
                player.getWorld().getBlockAt(x, 63, z).setType(Material.STONE);
            }
        }
        player.performCommand("dropparty start");
        waitSeconds(11);
        assertEquals(3, items().size());
        assertTrue(items().stream().allMatch(item -> item.getLocation().getY() == 62));
    }

    @Test
    void stoppingEndsIt() {
        player.performCommand("dropparty start");
        player.performCommand("dropparty stop");
        waitSeconds(20);
        assertEquals(0, items().size());
    }
}
