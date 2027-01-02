package com.leontab.pathmaker;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.player.PlayerMoveEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PathMakerPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(PathMakerPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void walk(int times) {
        for (int i = 0; i < times; i++) {
            for (int x : new int[]{0, 1}) {
                Location to = new Location(player.getWorld(), x + 0.5, 21, 0.5);
                server.getPluginManager().callEvent(new PlayerMoveEvent(player, to.clone().add(x == 0 ? 1 : -1, 0, 0),
                        to));
            }
        }
    }

    @Test
    void grassBecomesAPath() {
        Block grass = player.getWorld().getBlockAt(0, 20, 0);
        grass.setType(Material.GRASS_BLOCK);
        player.getWorld().getBlockAt(1, 20, 0).setType(Material.STONE);
        walk(29);
        assertEquals(Material.GRASS_BLOCK, grass.getType());
        walk(1);
        assertEquals(Material.COARSE_DIRT, grass.getType());
        walk(30);
        assertEquals(Material.DIRT_PATH, grass.getType());
        walk(50);
        assertEquals(Material.DIRT_PATH, grass.getType());
    }

    @Test
    void flyingLeavesNoTraces() {
        Block grass = player.getWorld().getBlockAt(0, 20, 0);
        grass.setType(Material.GRASS_BLOCK);
        player.setAllowFlight(true);
        player.setFlying(true);
        walk(40);
        assertEquals(Material.GRASS_BLOCK, grass.getType());
    }
}
