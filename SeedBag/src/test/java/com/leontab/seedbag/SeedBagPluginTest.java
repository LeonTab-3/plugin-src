package com.leontab.seedbag;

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

class SeedBagPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Block field;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        SeedBagPlugin plugin = MockBukkit.load(SeedBagPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "seedbag.give", true);
        field = player.getWorld().getBlockAt(10, 4, 10);
        for (int x = 0; x < 3; x++) {
            field.getRelative(x, 0, 0).setType(Material.FARMLAND);
        }
        player.performCommand("seedbag");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
                player.getInventory().getItemInMainHand(), field, BlockFace.UP, EquipmentSlot.HAND));
    }

    @Test
    void allFreeFieldsArePlanted() {
        player.getInventory().addItem(new ItemStack(Material.CARROT, 5));
        player.getInventory().setItemInOffHand(new ItemStack(Material.CARROT, 5));
        click();
        for (int x = 0; x < 3; x++) {
            assertEquals(Material.CARROTS, field.getRelative(x, 1, 0).getType());
        }
        assertTrue(field.getRelative(0, 1, 1).getType().isAir());
        int left = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            left += item != null && item.getType() == Material.CARROT ? item.getAmount() : 0;
        }
        assertEquals(7, left);
    }

    @Test
    void itNeedsSeeds() {
        player.nextMessage();
        click();
        assertEquals("§cHold seeds in your other hand.", player.nextMessage());
    }
}
