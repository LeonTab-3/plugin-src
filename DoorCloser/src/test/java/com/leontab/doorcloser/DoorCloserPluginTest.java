package com.leontab.doorcloser;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Openable;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DoorCloserPluginTest {

    private ServerMock server;
    private DoorCloserPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DoorCloserPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Block click(Material type) {
        Block block = player.getWorld().getBlockAt(5, 20, 5);
        block.setType(type);
        Openable data = (Openable) block.getBlockData();
        data.setOpen(true);
        block.setBlockData(data);
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, null, block,
                BlockFace.NORTH, EquipmentSlot.HAND));
        return block;
    }

    @Test
    void trapdoorsOnlyCloseIfYouWant() {
        Block block = click(Material.OAK_TRAPDOOR);
        server.getScheduler().performTicks(120);
        assertTrue(((Openable) block.getBlockData()).isOpen());
        plugin.getConfig().set("trapdoors", true);
        click(Material.OAK_TRAPDOOR);
        server.getScheduler().performTicks(99);
        assertTrue(((Openable) block.getBlockData()).isOpen());
        server.getScheduler().performTicks(2);
        assertFalse(((Openable) block.getBlockData()).isOpen());
    }
}
