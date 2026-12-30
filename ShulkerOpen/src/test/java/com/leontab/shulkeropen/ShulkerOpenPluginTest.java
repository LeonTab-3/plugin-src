package com.leontab.shulkeropen;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShulkerOpenPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ShulkerOpenPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void boxesCannotMove() {
        ItemStack box = new ItemStack(Material.RED_SHULKER_BOX);
        ItemStack stone = new ItemStack(Material.STONE);
        assertTrue(ShulkerOpenPlugin.isForbidden(box, null, null));
        assertTrue(ShulkerOpenPlugin.isForbidden(null, box, null));
        assertTrue(ShulkerOpenPlugin.isForbidden(stone, null, new ItemStack(Material.SHULKER_BOX)));
        assertFalse(ShulkerOpenPlugin.isForbidden(stone, stone, null));
    }

    @Test
    void withoutSneakingNothingOpens() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                new ItemStack(Material.SHULKER_BOX), null, BlockFace.SELF, EquipmentSlot.HAND));
        assertFalse(player.getOpenInventory().getTopInventory().getHolder() instanceof ShulkerOpenPlugin);
    }
}
