package com.leontab.musicalchairs;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MusicalChairsPluginTest {

    private static final int FEET_Y = 100;

    private ServerMock server;
    private MusicalChairsPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;
    private PlayerMock carl;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MusicalChairsPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        carl = server.addPlayer("Carl");
        alice.addAttachment(plugin, "musicalchairs.manage", true);
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                alice.getWorld().getBlockAt(x, FEET_Y - 1, z).setType(Material.STONE);
            }
        }
        for (PlayerMock player : List.of(alice, bob, carl)) {
            player.setLocation(new Location(alice.getWorld(), 0.5, FEET_Y, 0.5));
        }
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void start(PlayerMock... players) {
        for (PlayerMock player : players) {
            player.performCommand("musicalchairs");
        }
        alice.performCommand("musicalchairs start");
    }

    private void waitForSilence() {
        for (int i = 0; i < 20 * 20 && plugin.isMusicOn(); i++) {
            server.getScheduler().performOneTick();
        }
        assertFalse(plugin.isMusicOn());
    }

    private void sit(PlayerMock player, Block chair) {
        player.setLocation(chair.getLocation().clone().add(1, 0, 0));
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, null, chair,
                BlockFace.UP, EquipmentSlot.HAND));
    }

    @Test
    void theLastPlayerWithAChairWins() {
        start(alice, bob, carl);
        assertEquals(2, plugin.chairs().size());
        waitForSilence();
        sit(alice, plugin.chairs().get(0));
        sit(bob, plugin.chairs().get(0));
        assertTrue(plugin.isPlaying(carl));
        sit(bob, plugin.chairs().get(1));
        assertFalse(plugin.isPlaying(carl));
        assertEquals(1, plugin.chairs().size());
        Block last = plugin.chairs().get(0);
        waitForSilence();
        sit(bob, last);
        assertFalse(plugin.isPlaying(bob));
        assertTrue(bob.getInventory().contains(Material.DIAMOND, 5));
        assertFalse(alice.getInventory().contains(Material.DIAMOND));
        assertEquals(Material.AIR, last.getType());
    }

    @Test
    void nobodyCanSitWhileTheMusicPlays() {
        start(alice, bob);
        sit(bob, plugin.chairs().get(0));
        assertTrue(plugin.isPlaying(alice));
        assertTrue(plugin.isMusicOn());
    }

    @Test
    void theRoundStartsAgainWhenNobodySits() {
        start(alice, bob);
        waitForSilence();
        server.getScheduler().performTicks(15 * 20);
        assertTrue(plugin.isMusicOn());
        assertTrue(plugin.isPlaying(alice));
        assertTrue(plugin.isPlaying(bob));
    }

    @Test
    void leavingEndsTheGame() {
        start(alice, bob);
        bob.disconnect();
        assertFalse(plugin.isPlaying(alice));
        assertTrue(plugin.chairs().isEmpty());
        assertTrue(alice.getInventory().contains(Material.DIAMOND, 5));
    }

    @Test
    void theChairsNeverReplaceOtherBlocks() {
        Block flower = alice.getWorld().getBlockAt(3, FEET_Y, 0);
        flower.setType(Material.POPPY);
        start(alice, bob);
        assertFalse(plugin.isPlaying(alice));
        assertEquals(Material.POPPY, flower.getType());
    }
}
