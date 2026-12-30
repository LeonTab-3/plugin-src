package com.leontab.gravestones;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.event.block.BlockBreakEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GravestonesPluginTest {

    private ServerMock server;
    private GravestonesPlugin plugin;
    private PlayerMock player;
    private Block block;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(GravestonesPlugin.class);
        player = server.addPlayer("Player");
        block = player.getWorld().getBlockAt(4, 5, 4);
        plugin.build(block, new String[]{"Here lies", "Player", "today", "fell"});
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theStoneShowsTheName() {
        assertEquals(Material.OAK_SIGN, block.getType());
        assertEquals("Player", ((Sign) block.getState()).getLine(1));
        BlockBreakEvent event = new BlockBreakEvent(block, player);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
        assertEquals("§7Show some respect. Come back tomorrow.", player.nextMessage());
    }

    @Test
    void afterAWeekItIsGone() {
        plugin.clean(System.currentTimeMillis() + 6 * 86_400_000L);
        assertEquals(Material.OAK_SIGN, block.getType());
        plugin.clean(System.currentTimeMillis() + 8 * 86_400_000L);
        assertEquals(Material.AIR, block.getType());
    }
}
