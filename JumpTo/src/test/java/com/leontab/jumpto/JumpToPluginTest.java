package com.leontab.jumpto;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JumpToPluginTest {

    private ServerMock server;
    private JumpToPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(JumpToPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "jumpto.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void youNeverLandInAWall() {
        Block block = player.getWorld().getBlockAt(10, 4, 10);
        plugin.jump(player, block);
        assertEquals(5, player.getLocation().getY());
        assertEquals(10.5, player.getLocation().getX());
        player.getWorld().getBlockAt(10, 6, 10).setType(Material.STONE);
        plugin.jump(player, block);
        assertEquals(7, player.getLocation().getY());
    }

    @Test
    void theSkyIsNoBlock() {
        plugin.jump(player, null);
        assertEquals("§cThere is no block in this direction.", player.nextMessage());
    }
}
