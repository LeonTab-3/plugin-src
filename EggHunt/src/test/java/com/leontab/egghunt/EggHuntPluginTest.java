package com.leontab.egghunt;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EggHuntPluginTest {

    private ServerMock server;
    private EggHuntPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(EggHuntPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        alice.addAttachment(plugin, "egghunt.manage", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Block anyEgg() {
        return plugin.getEggs().iterator().next();
    }

    private void click(Player player, Block block, Action action) {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, action, null, block, BlockFace.UP));
    }

    @Test
    void whoFindsTheMostWins() {
        alice.performCommand("egghunt start 3");
        assertEquals(3, plugin.getEggs().size());
        Block first = anyEgg();
        assertEquals(Material.TURTLE_EGG, first.getType());
        click(bob, first, Action.RIGHT_CLICK_BLOCK);
        assertEquals(Material.AIR, first.getType());
        click(bob, first, Action.RIGHT_CLICK_BLOCK); // It is gone
        click(alice, anyEgg(), Action.LEFT_CLICK_BLOCK);
        click(bob, anyEgg(), Action.LEFT_CLICK_BLOCK);
        assertTrue(bob.getInventory().contains(Material.DIAMOND, 3));
        assertFalse(alice.getInventory().contains(Material.DIAMOND));
    }

    @Test
    void stoppingRemovesTheEggs() {
        alice.performCommand("egghunt start");
        List<Block> eggs = List.copyOf(plugin.getEggs());
        assertEquals(10, eggs.size());
        click(alice, eggs.get(0), Action.RIGHT_CLICK_BLOCK);
        alice.performCommand("egghunt stop");
        assertTrue(eggs.stream().allMatch(egg -> egg.getType() == Material.AIR));
        assertFalse(alice.getInventory().contains(Material.DIAMOND));
    }

    @Test
    void steppingOnAnEggDoesNothing() {
        alice.performCommand("egghunt start 1");
        Block egg = anyEgg();
        click(bob, egg, Action.PHYSICAL);
        assertEquals(Material.TURTLE_EGG, egg.getType());
        assertTrue(plugin.getEggs().contains(egg));
    }

    @Test
    void theTimeEndsTheHunt() {
        alice.performCommand("egghunt start 2");
        click(bob, anyEgg(), Action.RIGHT_CLICK_BLOCK);
        server.getScheduler().performTicks(300 * 20L);
        assertTrue(plugin.getEggs().isEmpty());
        assertTrue(bob.getInventory().contains(Material.DIAMOND, 3));
    }
}
