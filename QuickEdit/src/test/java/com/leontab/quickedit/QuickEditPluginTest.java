package com.leontab.quickedit;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuickEditPluginTest {

    private ServerMock server;
    private QuickEditPlugin plugin;
    private PlayerMock player;
    private World world;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(QuickEditPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "quickedit.use", true);
        world = player.getWorld();
        player.setLocation(new Location(world, 0.5, 20, 0.5));
        player.performCommand("quickedit 1");
        player.setLocation(new Location(world, 2.5, 21, -3.5));
        player.performCommand("quickedit 2");
        player.nextMessage();
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void everythingBetweenTheCornersChanges() {
        player.performCommand("quickedit set stone");
        assertEquals("§a30 blocks changed.", player.nextMessage());
        assertEquals(Material.STONE, world.getBlockAt(0, 20, 0).getType());
        assertEquals(Material.STONE, world.getBlockAt(2, 21, -4).getType());
        assertEquals(Material.AIR, world.getBlockAt(3, 21, -4).getType());
        world.getBlockAt(1, 20, -1).setType(Material.DIRT);
        player.performCommand("quickedit replace dirt glass");
        assertEquals("§a1 blocks changed.", player.nextMessage());
        player.performCommand("quickedit undo");
        assertEquals("§e1 blocks are as they were.", player.nextMessage());
        assertEquals(Material.DIRT, world.getBlockAt(1, 20, -1).getType());
        player.performCommand("quickedit undo");
        assertEquals(Material.AIR, world.getBlockAt(0, 20, 0).getType());
        player.nextMessage();
        player.performCommand("quickedit undo");
        assertEquals("§cThere is nothing to take back.", player.nextMessage());
    }

    @Test
    void mistakesAreExplained() {
        player.performCommand("quickedit set banana");
        assertEquals("§cThere is no block called banana.", player.nextMessage());
        plugin.getConfig().set("max-blocks", 29);
        player.performCommand("quickedit set stone");
        assertEquals("§cThis is too big. 29 blocks are the most.", player.nextMessage());
    }
}
