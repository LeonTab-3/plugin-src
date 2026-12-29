package com.leontab.torcharrows;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.ArrowMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** The hit is tested by the player in .github/scripts/play.js. */
class TorchArrowsPluginTest {

    private ServerMock server;
    private TorchArrowsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(TorchArrowsPlugin.class);
        player = server.addPlayer("Player");
        player.setGameMode(GameMode.SURVIVAL);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Entity shoot(Material otherHand) {
        player.getInventory().setItemInOffHand(new ItemStack(otherHand, 3));
        Entity arrow = new ArrowMock(server, UUID.randomUUID());
        server.getPluginManager().callEvent(new EntityShootBowEvent(player, new ItemStack(Material.BOW),
                new ItemStack(Material.ARROW), arrow, EquipmentSlot.HAND, 1, true));
        return arrow;
    }

    private boolean hasTorch(Entity arrow) {
        return arrow.getPersistentDataContainer().has(new NamespacedKey(plugin, "torch"), PersistentDataType.STRING);
    }

    @Test
    void aShotTakesOneTorch() {
        assertTrue(hasTorch(shoot(Material.TORCH)));
        assertEquals(2, player.getInventory().getItemInOffHand().getAmount());
    }

    @Test
    void otherItemsAreNotUsed() {
        assertFalse(hasTorch(shoot(Material.BREAD)));
        assertEquals(3, player.getInventory().getItemInOffHand().getAmount());
    }

    @Test
    void torchesHoldOnWallsAndFloors() {
        assertEquals(Material.TORCH, TorchArrowsPlugin.formOf(Material.TORCH, BlockFace.UP));
        assertEquals(Material.WALL_TORCH, TorchArrowsPlugin.formOf(Material.TORCH, BlockFace.NORTH));
        assertEquals(Material.SOUL_WALL_TORCH, TorchArrowsPlugin.formOf(Material.SOUL_TORCH, BlockFace.WEST));
        assertNull(TorchArrowsPlugin.formOf(Material.TORCH, BlockFace.DOWN));
    }
}
