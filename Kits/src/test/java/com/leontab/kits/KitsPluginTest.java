package com.leontab.kits;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class KitsPluginTest {

    private ServerMock server;
    private KitsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(KitsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean has(Material material, int amount) {
        return player.getInventory().containsAtLeast(new ItemStack(material), amount);
    }

    @Test
    void kitHasACooldown() {
        player.performCommand("kit starter");
        assertTrue(has(Material.BREAD, 16));
        player.performCommand("kit starter");
        assertFalse(has(Material.BREAD, 17));

        plugin.clock = Clock.offset(Clock.systemUTC(), Duration.ofHours(25));
        player.performCommand("kit starter");
        assertTrue(has(Material.BREAD, 32));
    }

    @Test
    void everyKitHasItsOwnCooldown() {
        player.performCommand("kit starter");
        player.performCommand("kit builder");
        assertTrue(has(Material.GLASS, 32));
    }

    @Test
    void restrictedKitNeedsThePermission() {
        player.performCommand("kit vip");
        assertFalse(has(Material.DIAMOND, 1));
        player.addAttachment(plugin, "kits.vip", true);
        player.performCommand("kit vip");
        assertTrue(has(Material.DIAMOND, 5));
    }

    @Test
    void waitingTimeIsReadable() {
        assertEquals("1m", KitsPlugin.format(Duration.ofSeconds(5)));
        assertEquals("59m", KitsPlugin.format(Duration.ofMinutes(59)));
        assertEquals("23h 5m", KitsPlugin.format(Duration.ofMinutes(23 * 60 + 5)));
    }
}
