package com.leontab.animalfeeder;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Barrel;
import org.bukkit.block.Block;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AnimalFeederPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(AnimalFeederPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyNamedBarrelsFeed() {
        Block block = player.getWorld().getBlockAt(5, 10, 5);
        block.setType(Material.BARREL);
        assertFalse(AnimalFeederPlugin.isFeeder(block.getState()));
        block.setType(Material.STONE);
        assertFalse(AnimalFeederPlugin.isFeeder(block.getState()));
        Barrel barrel = barrel("feeder");
        assertTrue(AnimalFeederPlugin.isFeeder(barrel));
        assertFalse(AnimalFeederPlugin.isFeeder(barrel("Chest")));
    }

    private Barrel barrel(String name) {
        Block block = player.getWorld().getBlockAt(6, 10, 5);
        block.setType(Material.BARREL);
        Barrel barrel = (Barrel) block.getState();
        barrel.setCustomName(name);
        return barrel;
    }
}
