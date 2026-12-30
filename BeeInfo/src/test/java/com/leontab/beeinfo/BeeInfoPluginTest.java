package com.leontab.beeinfo;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BeeInfoPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(BeeInfoPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theHoneyIsDrawn() {
        assertEquals("§6■■§7■■■§e  1 bee inside", BeeInfoPlugin.describe(2, 5, 1, false));
        assertEquals("§6■■■■■§7§e  3 bees inside§a  You can harvest it safely.",
                BeeInfoPlugin.describe(5, 5, 3, true));
    }

    @Test
    void wallsStopTheSmoke() {
        Block hive = player.getWorld().getBlockAt(5, 20, 5);
        assertFalse(BeeInfoPlugin.hasSmoke(hive));
        hive.getRelative(BlockFace.DOWN, 2).setType(Material.STONE);
        assertFalse(BeeInfoPlugin.hasSmoke(hive));
    }
}
