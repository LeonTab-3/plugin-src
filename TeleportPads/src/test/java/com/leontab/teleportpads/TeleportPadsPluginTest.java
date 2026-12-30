package com.leontab.teleportpads;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TeleportPadsPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Block one;
    private Block two;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(TeleportPadsPlugin.class);
        player = server.addPlayer("Player");
        one = pad(5);
        two = pad(50);
        player.teleport(one.getLocation().add(0.5, 0, 0.5));
        player.performCommand("pad");
        player.teleport(two.getLocation().add(0.5, 0, 0.5));
        player.performCommand("pad");
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Block pad(int x) {
        player.getWorld().getBlockAt(x, 9, 0).setType(Material.GOLD_BLOCK);
        Block block = player.getWorld().getBlockAt(x, 10, 0);
        block.setType(Material.LIGHT_WEIGHTED_PRESSURE_PLATE);
        return block;
    }

    private void step(Block block) {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.PHYSICAL, null, block,
                BlockFace.SELF));
    }

    @Test
    void padsAreLinked() {
        assertEquals("§aBoth pads are linked!", player.nextMessage());
        step(two);
        assertEquals(5, player.getLocation().getBlockX());
        step(one);
        assertEquals(5, player.getLocation().getBlockX());
        player.getWorld().setFullTime(player.getWorld().getFullTime() + 100);
        step(one);
        assertEquals(50, player.getLocation().getBlockX());
    }

    @Test
    void breakingRemovesBoth() {
        server.getPluginManager().callEvent(new BlockBreakEvent(one, player));
        step(two);
        assertEquals(50, player.getLocation().getBlockX());
    }
}
