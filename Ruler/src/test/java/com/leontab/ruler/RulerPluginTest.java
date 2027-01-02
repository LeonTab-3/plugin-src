package com.leontab.ruler;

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

class RulerPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        RulerPlugin plugin = MockBukkit.load(RulerPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "ruler.give", true);
        player.performCommand("ruler");
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String click(int x, int y, int z) {
        Block block = player.getWorld().getBlockAt(x, y, z);
        block.setType(Material.STONE);
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
                player.getInventory().getItem(0), block, BlockFace.UP, EquipmentSlot.HAND));
        return player.nextMessage();
    }

    @Test
    void itMeasures() {
        assertEquals("§eNow right-click the other block.", click(0, 10, 0));
        assertEquals("§a4 x 1 x 5 blocks, 20 in all. The straight way is 5.0 blocks long.", click(-3, 10, 4));
        assertEquals("§eNow right-click the other block.", click(0, 10, 0));
        assertEquals("§a1 x 1 x 1 blocks, 1 in all. The straight way is 0.0 blocks long.", click(0, 10, 0));
    }

    @Test
    void usualSticksDoNothing() {
        player.getInventory().setItem(0, new ItemStack(Material.STICK));
        assertNull(click(0, 10, 0));
    }
}
