package com.leontab.greenhouse;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GreenhousePluginTest {

    private ServerMock server;
    private GreenhousePlugin plugin;
    private PlayerMock player;
    private Block plant;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(GreenhousePlugin.class);
        player = server.addPlayer("Player");
        plant = player.getWorld().getBlockAt(2, 10, 2);
        plant.setType(Material.WHEAT);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void glassHelps() {
        assertFalse(plugin.isUnderGlass(plant));
        plant.getRelative(0, 5, 0).setType(Material.BLUE_STAINED_GLASS);
        assertTrue(plugin.isUnderGlass(plant));
    }

    @Test
    void otherRoofsDoNot() {
        plant.getRelative(0, 5, 0).setType(Material.GLASS);
        plant.getRelative(0, 3, 0).setType(Material.STONE);
        assertFalse(plugin.isUnderGlass(plant));
    }

    @Test
    void theRoofMustNotBeTooHigh() {
        plant.getRelative(0, 11, 0).setType(Material.GLASS);
        assertFalse(plugin.isUnderGlass(plant));
    }
}
