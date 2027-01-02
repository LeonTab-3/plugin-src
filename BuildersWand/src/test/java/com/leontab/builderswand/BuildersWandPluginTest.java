package com.leontab.builderswand;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BuildersWandPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        BuildersWandPlugin plugin = MockBukkit.load(BuildersWandPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "builderswand.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyConnectedBlocksCount() {
        World world = player.getWorld();
        for (int x = 0; x < 20; x++) {
            world.getBlockAt(x, 20, 0).setType(x == 3 ? Material.DIRT : Material.STONE);
        }
        assertEquals(3, BuildersWandPlugin.findPlaces(world.getBlockAt(0, 20, 0), BlockFace.UP, 9).size());
        assertEquals(9, BuildersWandPlugin.findPlaces(world.getBlockAt(10, 20, 0), BlockFace.UP, 9).size());
        world.getBlockAt(1, 21, 0).setType(Material.STONE);
        assertEquals(List.of(world.getBlockAt(0, 21, 0)),
                BuildersWandPlugin.findPlaces(world.getBlockAt(0, 20, 0), BlockFace.UP, 9));
    }

    @Test
    void theBlocksHaveToBePaid() {
        World world = player.getWorld();
        for (int x = 0; x < 5; x++) {
            world.getBlockAt(x, 20, 0).setType(Material.STONE);
        }
        player.setLocation(new Location(world, 2, 30, 20));
        player.performCommand("builderswand");
        player.nextMessage();
        player.getInventory().addItem(new ItemStack(Material.STONE, 3));
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
                player.getInventory().getItem(0), world.getBlockAt(2, 20, 0), BlockFace.UP, EquipmentSlot.HAND));
        assertEquals("§cYou have no more of these blocks.", player.nextMessage());
        assertEquals(Material.STONE, world.getBlockAt(1, 21, 0).getType());
        assertEquals(Material.STONE, world.getBlockAt(2, 21, 0).getType());
        assertEquals(Material.STONE, world.getBlockAt(3, 21, 0).getType());
        assertEquals(Material.AIR, world.getBlockAt(0, 21, 0).getType());
        assertFalse(player.getInventory().contains(Material.STONE));
    }
}
