package com.leontab.builderswand;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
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
}
