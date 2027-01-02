package com.leontab.streetlights;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StreetLightsPluginTest {

    private ServerMock server;
    private StreetLightsPlugin plugin;
    private PlayerMock player;
    private Block lamp;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(StreetLightsPlugin.class);
        player = server.addPlayer("Player");
        lamp = player.getWorld().getBlockAt(2, 10, 2);
        lamp.getRelative(BlockFace.DOWN).setType(Material.OAK_FENCE);
        lamp.setType(Material.REDSTONE_LAMP);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click(Block block) {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, null, block,
                BlockFace.UP, EquipmentSlot.HAND));
    }

    @Test
    void onlyLampsOnPostsAreStreetLights() {
        click(lamp);
        assertEquals("§aThis lamp is a street light now.", player.nextMessage());
        assertTrue(plugin.isLight(lamp));
        Block other = player.getWorld().getBlockAt(5, 10, 5);
        other.setType(Material.REDSTONE_LAMP);
        click(other);
        assertFalse(plugin.isLight(other));
    }

    @Test
    void theyStayOnInTheDark() {
        click(lamp);
        player.getWorld().setTime(15000);
        BlockRedstoneEvent event = new BlockRedstoneEvent(lamp, 15, 0);
        server.getPluginManager().callEvent(event);
        assertEquals(15, event.getNewCurrent());
        player.getWorld().setTime(3000);
        event = new BlockRedstoneEvent(lamp, 15, 0);
        server.getPluginManager().callEvent(event);
        assertEquals(0, event.getNewCurrent());
    }

    @Test
    void brokenLampsAreForgotten() {
        click(lamp);
        lamp.setType(Material.AIR);
        player.getWorld().loadChunk(0, 0);
        server.getScheduler().performTicks(100);
        assertFalse(plugin.isLight(lamp));
    }
}
