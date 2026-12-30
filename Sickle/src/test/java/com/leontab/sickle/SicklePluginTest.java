package com.leontab.sickle;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockBreakEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SicklePluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        SicklePlugin plugin = MockBukkit.load(SicklePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "sickle.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void otherBlocksAreNotTouched() {
        Block block = player.getWorld().getBlockAt(0, 10, 0);
        block.setType(Material.STONE);
        assertFalse(SicklePlugin.isRipe(block));
        player.performCommand("sickle");
        player.getInventory().setHeldItemSlot(0);
        BlockBreakEvent event = new BlockBreakEvent(block, player);
        server.getPluginManager().callEvent(event);
        assertFalse(event.isCancelled());
    }
}
