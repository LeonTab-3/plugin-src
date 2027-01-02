package com.leontab.mirrorbuild;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MirrorBuildPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private World world;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MirrorBuildPlugin plugin = MockBukkit.load(MirrorBuildPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "mirrorbuild.use", true);
        world = player.getWorld();
        player.setLocation(new Location(world, 10.5, 20, 10.5));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void place(int x, int z) {
        Block block = world.getBlockAt(x, 20, z);
        BlockState before = block.getState();
        block.setType(Material.STONE);
        server.getPluginManager().callEvent(new BlockPlaceEvent(block, before, block,
                new ItemStack(Material.STONE), player, true, EquipmentSlot.HAND));
        server.getScheduler().performTicks(2);
    }

    private Material at(int x, int z) {
        return world.getBlockAt(x, 20, z).getType();
    }

    @Test
    void copiesAppearAndCost() {
        player.getInventory().addItem(new ItemStack(Material.STONE, 4));
        player.performCommand("mirror x");
        place(12, 11);
        assertEquals(Material.STONE, at(8, 11));
        assertEquals(Material.AIR, at(12, 9));
        player.performCommand("mirror both");
        place(13, 13);
        assertEquals(Material.STONE, at(7, 13));
        assertEquals(Material.STONE, at(13, 7));
        assertEquals(Material.STONE, at(7, 7));
        assertTrue(player.getInventory().isEmpty());
        place(14, 14);
        assertEquals(Material.AIR, at(6, 14));
    }

    @Test
    void theMirrorGoesAway() {
        player.getInventory().addItem(new ItemStack(Material.STONE, 4));
        player.performCommand("mirror z");
        player.performCommand("mirror off");
        place(12, 12);
        assertEquals(Material.AIR, at(12, 8));
    }
}
