package com.leontab.highjump;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HighJumpPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        HighJumpPlugin plugin = MockBukkit.load(HighJumpPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "highjump.use", true);
        for (int y : new int[]{20, 30, 40}) {
            player.getWorld().getBlockAt(0, y, 0).setType(Material.STONE);
        }
        player.teleport(new Location(player.getWorld(), 0.5, 21, 0.5));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private int run(String command) {
        player.performCommand(command);
        return player.getLocation().getBlockY();
    }

    @Test
    void floorsAreFound() {
        assertEquals(31, run("ascend"));
        assertEquals(41, run("top"));
        assertEquals(41, run("top"));
        assertEquals(31, run("descend"));
        assertEquals(21, run("descend"));
        assertEquals(5, run("descend"));
    }

    @Test
    void lowFloorsAreSkipped() {
        player.getWorld().getBlockAt(0, 32, 0).setType(Material.STONE);
        assertEquals(33, run("ascend"));
    }
}
