package com.leontab.ropebridge;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RopeBridgePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private World world;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        RopeBridgePlugin plugin = MockBukkit.load(RopeBridgePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "ropebridge.give", true);
        world = player.getWorld();
        player.performCommand("ropebridge");
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click(int x) {
        Block block = world.getBlockAt(x, 50, 0);
        block.setType(Material.STONE);
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
                player.getInventory().getItem(0), block, BlockFace.UP, EquipmentSlot.HAND));
    }

    @Test
    void theBridgeHangsDown() {
        player.getInventory().addItem(new ItemStack(Material.OAK_SLAB, 20));
        click(0);
        assertEquals("§eNow right-click the other side.", player.nextMessage());
        click(16);
        assertEquals("§aThe bridge is ready. It has 15 blocks.", player.nextMessage());
        assertEquals(Material.OAK_SLAB, world.getBlockAt(8, 48, 0).getType());
        assertEquals(Material.OAK_SLAB, world.getBlockAt(1, 50, 0).getType());
        assertTrue(player.getInventory().containsAtLeast(new ItemStack(Material.OAK_SLAB), 5));
        assertFalse(player.getInventory().containsAtLeast(new ItemStack(Material.OAK_SLAB), 6));
    }

    @Test
    void itNeedsSlabsAndAnEnd() {
        click(0);
        click(16);
        player.nextMessage();
        assertEquals("§cYou need 15 oak slabs.", player.nextMessage());
        click(0);
        click(90);
        player.nextMessage();
        assertEquals("§cThe rope is only 40 blocks long.", player.nextMessage());
    }
}
