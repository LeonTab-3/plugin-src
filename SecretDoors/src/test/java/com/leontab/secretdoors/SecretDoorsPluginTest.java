package com.leontab.secretdoors;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SecretDoorsPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Block lower;
    private Block upper;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        SecretDoorsPlugin plugin = MockBukkit.load(SecretDoorsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "secretdoors.give", true);
        lower = player.getWorld().getBlockAt(3, 10, 3);
        upper = player.getWorld().getBlockAt(3, 11, 3);
        lower.setType(Material.STONE);
        upper.setType(Material.BRICKS);
        player.performCommand("secretkey");
        ItemStack key = player.getInventory().getItemInMainHand();
        click(lower, key);
        click(upper, key);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click(Block block, ItemStack item) {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, item, block,
                BlockFace.NORTH, EquipmentSlot.HAND));
    }

    @Test
    void theDoorOpensAndCloses() {
        click(upper, null);
        assertTrue(lower.isEmpty());
        assertTrue(upper.isEmpty());
        server.getScheduler().performTicks(61);
        assertEquals(Material.STONE, lower.getType());
        assertEquals(Material.BRICKS, upper.getType());
    }

    @Test
    void itWaitsForPlayersInside() {
        click(upper, null);
        player.setLocation(new Location(player.getWorld(), 3.5, 10, 3.5));
        server.getScheduler().performTicks(61);
        assertTrue(lower.isEmpty());
        player.setLocation(new Location(player.getWorld(), 8.5, 10, 3.5));
        server.getScheduler().performTicks(11);
        assertEquals(Material.STONE, lower.getType());
    }

    @Test
    void partsCanBeUsualBlocksAgain() {
        click(upper, player.getInventory().getItemInMainHand());
        click(lower, null);
        assertTrue(lower.isEmpty());
        assertEquals(Material.BRICKS, upper.getType());
        click(upper, null);
        assertEquals(Material.BRICKS, upper.getType());
    }

    @Test
    void theWallComesBackWhenTheServerStops() {
        click(upper, null);
        server.getPluginManager().disablePlugins();
        assertEquals(Material.STONE, lower.getType());
    }
}
