package com.leontab.quicksoup;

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

class QuickSoupPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(QuickSoupPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Material drink() {
        player.getInventory().setItem(0, new ItemStack(Material.MUSHROOM_STEW));
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItem(0), null, BlockFace.SELF, EquipmentSlot.HAND));
        return player.getInventory().getItem(0).getType();
    }

    @Test
    void soupHealsFirst() {
        player.setHealth(10);
        player.setFoodLevel(10);
        assertEquals(Material.BOWL, drink());
        assertEquals(17, player.getHealth());
        assertEquals(10, player.getFoodLevel());
        drink();
        assertEquals(20, player.getHealth());
        drink();
        assertEquals(16, player.getFoodLevel());
        drink();
        assertEquals(20, player.getFoodLevel());
        assertEquals(Material.MUSHROOM_STEW, drink());
    }

    @Test
    void otherFoodIsNotTouched() {
        player.setHealth(10);
        player.getInventory().setItem(0, new ItemStack(Material.BREAD));
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItem(0), null, BlockFace.SELF, EquipmentSlot.HAND));
        assertEquals(10, player.getHealth());
    }
}
