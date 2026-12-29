package com.leontab.chestlock;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChestLockPluginTest {

    private ServerMock server;
    private ChestLockPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;
    private Block chest;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ChestLockPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        chest = alice.getWorld().getBlockAt(0, 50, 0);
        chest.setType(Material.CHEST);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    /** Returns whether the chest opens. */
    private boolean click(PlayerMock player) {
        PlayerInteractEvent event = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, null, chest,
                BlockFace.UP);
        server.getPluginManager().callEvent(event);
        return event.useInteractedBlock() != Event.Result.DENY;
    }

    private boolean canBreak(PlayerMock player) {
        BlockBreakEvent event = new BlockBreakEvent(chest, player);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    private void lock() {
        alice.performCommand("lock");
        assertFalse(click(alice)); // This click only locks
        assertTrue(plugin.isLocked(chest));
    }

    @Test
    void onlyTheOwnerCanOpenAndBreak() {
        assertTrue(click(bob));
        lock();
        assertTrue(click(alice));
        assertFalse(click(bob));
        assertFalse(canBreak(bob));
        assertTrue(canBreak(alice));
    }

    @Test
    void friendsCanOpenButNotBreak() {
        lock();
        alice.performCommand("chesttrust Bob");
        click(alice);
        assertTrue(click(bob));
        assertFalse(canBreak(bob));
        alice.performCommand("chesttrust Bob");
        click(alice);
        assertFalse(click(bob));
    }

    @Test
    void strangersCannotUnlock() {
        lock();
        bob.performCommand("unlock");
        click(bob);
        assertTrue(plugin.isLocked(chest));
        bob.setOp(true);
        bob.addAttachment(plugin, "chestlock.bypass", true);
        bob.performCommand("unlock");
        click(bob);
        assertFalse(plugin.isLocked(chest));
    }

    @Test
    void otherBlocksAreIgnored() {
        chest.setType(Material.CRAFTING_TABLE);
        alice.performCommand("lock");
        assertTrue(click(alice));
        assertFalse(plugin.isLocked(chest));
    }

    @Test
    void pistonsCannotBreakAShulkerBox() {
        chest.setType(Material.SHULKER_BOX);
        BlockPistonExtendEvent open = new BlockPistonExtendEvent(chest.getRelative(BlockFace.WEST), List.of(chest),
                BlockFace.EAST);
        server.getPluginManager().callEvent(open);
        assertFalse(open.isCancelled());
        lock();
        BlockPistonExtendEvent locked = new BlockPistonExtendEvent(chest.getRelative(BlockFace.WEST), List.of(chest),
                BlockFace.EAST);
        server.getPluginManager().callEvent(locked);
        assertTrue(locked.isCancelled());
    }
}
