package com.leontab.shapes;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShapesPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        ShapesPlugin plugin = MockBukkit.load(ShapesPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "shapes.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void shapesAreHollow() {
        assertTrue(ShapesPlugin.isIn("ball", 5, 0, 0, 5, 1));
        assertFalse(ShapesPlugin.isIn("ball", 0, 0, 0, 5, 1));
        assertFalse(ShapesPlugin.isIn("dome", 0, -5, 0, 5, 1));
        assertTrue(ShapesPlugin.isIn("pyramid", 0, 5, 0, 5, 1));
        assertTrue(ShapesPlugin.isIn("pyramid", 5, 0, -3, 5, 1));
        assertFalse(ShapesPlugin.isIn("pyramid", 5, 1, 0, 5, 1));
        assertTrue(ShapesPlugin.isIn("cylinder", 0, 3, 4, 4, 4));
        assertFalse(ShapesPlugin.isIn("cylinder", 0, 4, 4, 4, 4));
    }

    @Test
    void theShapeCanBeTakenAway() {
        player.setLocation(new Location(player.getWorld(), 0.5, 20, 0.5));
        player.getInventory().setItemInMainHand(new ItemStack(Material.STONE));
        player.performCommand("shape disc 1");
        assertEquals("§a9 blocks. Use /shape undo to take them away.", player.nextMessage());
        assertEquals(Material.STONE, player.getWorld().getBlockAt(1, 20, 0).getType());
        player.performCommand("shape undo");
        assertEquals(Material.AIR, player.getWorld().getBlockAt(1, 20, 0).getType());
        player.nextMessage();
        player.performCommand("shape ball 31");
        assertEquals("§cThe highest radius is 30.", player.nextMessage());
    }
}
