package com.leontab.portablehole;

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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PortableHolePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Block wall;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        PortableHolePlugin plugin = MockBukkit.load(PortableHolePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "portablehole.give", true);
        player.performCommand("portablehole");
        player.nextMessage();
        player.setLocation(new Location(player.getWorld(), 0.5, 5, 0.5));
        wall = player.getWorld().getBlockAt(0, 6, 3);
        for (int z = 0; z < 2; z++) {
            wall.getRelative(0, 0, z).setType(Material.STONE);
            wall.getRelative(0, -1, z).setType(Material.BRICKS);
        }
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click(BlockFace face) {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
                player.getInventory().getItemInMainHand(), wall, face, EquipmentSlot.HAND));
    }

    @Test
    void theWallComesBack() {
        click(BlockFace.NORTH);
        assertEquals(Material.AIR, wall.getType());
        assertEquals(Material.AIR, wall.getRelative(0, -1, 1).getType());
        player.setLocation(new Location(player.getWorld(), 0.5, 5, 3.5));
        server.getScheduler().performTicks(100);
        assertEquals(Material.STONE, wall.getType());
        assertEquals(Material.BRICKS, wall.getRelative(0, -1, 1).getType());
        assertEquals(7, player.getLocation().getY());
    }

    @Test
    void theFloorStaysClosed() {
        click(BlockFace.UP);
        assertEquals("§cClick a wall, not the floor.", player.nextMessage());
        assertEquals(Material.STONE, wall.getType());
    }
}
