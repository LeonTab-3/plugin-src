package com.leontab.treasurehunt;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockBreakEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class TreasureHuntPluginTest {

    private ServerMock server;
    private TreasureHuntPlugin plugin;
    private PlayerMock player;
    private Block block;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(TreasureHuntPlugin.class);
        player = server.addPlayer("Player");
        block = player.getWorld().getBlockAt(100, 50, 0);
        block.setType(Material.STONE);
        plugin.hideAt(block);
        clearMessages();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void clearMessages() {
        while (player.nextMessage() != null) {
            // Only the messages of the tests count
        }
    }

    private void dig() {
        server.getPluginManager().callEvent(new BlockBreakEvent(block, player));
    }

    private String askAt(int x) {
        player.setLocation(new Location(player.getWorld(), x, 80, 0));
        player.performCommand("treasure");
        return player.nextMessage();
    }

    @Test
    void finderGetsTheLootOnce() {
        assertEquals(Material.CHEST, block.getType());
        dig();
        assertTrue(player.getInventory().contains(Material.DIAMOND, 6));
        assertEquals(Material.STONE, block.getType());
        assertNull(plugin.getTreasure());
        dig();
        assertTrue(player.getInventory().contains(Material.DIAMOND, 6));
    }

    @Test
    void hintsGetWarmer() {
        assertTrue(askAt(-900).contains("Freezing"));
        assertTrue(askAt(100).contains("before you ask again"));
        plugin.clock = Clock.offset(Clock.systemUTC(), Duration.ofSeconds(16));
        assertTrue(askAt(100).contains("Dig here"));
    }

    @Test
    void huntGoesOnAfterARestart() {
        server.getPluginManager().disablePlugin(plugin);
        server.getPluginManager().enablePlugin(plugin);
        assertEquals(block, plugin.getTreasure());
        player.setOp(true);
        player.performCommand("treasure stop");
        assertEquals(Material.STONE, block.getType());
        assertNull(plugin.getTreasure());
    }

    @Test
    void onlyOpsStopTheHunt() {
        player.performCommand("treasure stop");
        assertNotNull(plugin.getTreasure());
    }
}
