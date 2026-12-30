package com.leontab.paintbrush;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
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

class PaintBrushPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        PaintBrushPlugin plugin = MockBukkit.load(PaintBrushPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "paintbrush.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theKindOfBlockStays() {
        assertEquals(Material.LIGHT_BLUE_WOOL, PaintBrushPlugin.paint(Material.RED_WOOL, Material.LIGHT_BLUE_DYE));
        assertEquals(Material.RED_CONCRETE, PaintBrushPlugin.paint(Material.LIGHT_GRAY_CONCRETE, Material.RED_DYE));
        assertEquals(Material.LIME_STAINED_GLASS, PaintBrushPlugin.paint(Material.GLASS, Material.LIME_DYE));
        assertNull(PaintBrushPlugin.paint(Material.STONE, Material.RED_DYE));
        assertNull(PaintBrushPlugin.paint(Material.BLUE_ICE, Material.RED_DYE));
        assertNull(PaintBrushPlugin.paint(Material.RED_WOOL, Material.STICK));
    }

    @Test
    void aClickPaints() {
        player.performCommand("paintbrush");
        player.getInventory().setItemInOffHand(new ItemStack(Material.BLACK_DYE));
        Block block = player.getWorld().getBlockAt(3, 10, 3);
        block.setType(Material.WHITE_WOOL);
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
                player.getInventory().getItem(0), block, BlockFace.UP, EquipmentSlot.HAND));
        assertEquals(Material.BLACK_WOOL, block.getType());
    }
}
