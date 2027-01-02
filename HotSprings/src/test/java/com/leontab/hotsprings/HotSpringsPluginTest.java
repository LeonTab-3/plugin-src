package com.leontab.hotsprings;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HotSpringsPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Block feet;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(HotSpringsPlugin.class);
        player = server.addPlayer("Player");
        feet = player.getLocation().getBlock();
        feet.setType(Material.WATER);
        feet.getRelative(BlockFace.DOWN).setType(Material.WATER);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void warmWaterHeals() {
        feet.getRelative(0, -2, 0).setType(Material.MAGMA_BLOCK);
        player.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 1000, 0));
        server.getScheduler().performTicks(80);
        assertNull(player.nextMessage());
        server.getScheduler().performTicks(40);
        assertEquals("§bAhh, the warm water feels good.", player.nextMessage());
        assertTrue(player.hasPotionEffect(PotionEffectType.REGENERATION));
        assertFalse(player.hasPotionEffect(PotionEffectType.POISON));
    }

    @Test
    void bubblesAreWaterToo() {
        feet.setType(Material.BUBBLE_COLUMN);
        assertFalse(HotSpringsPlugin.isWarm(feet));
        feet.getRelative(0, -2, 0).setType(Material.MAGMA_BLOCK);
        assertTrue(HotSpringsPlugin.isWarm(feet));
    }

    @Test
    void coldWaterDoesNothing() {
        assertFalse(HotSpringsPlugin.isWarm(feet));
        server.getScheduler().performTicks(200);
        assertNull(player.nextMessage());
    }
}
