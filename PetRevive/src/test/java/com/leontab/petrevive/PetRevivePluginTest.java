package com.leontab.petrevive;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Wolf;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class PetRevivePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Wolf wolf;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(PetRevivePlugin.class);
        player = server.addPlayer("Player");
        wolf = player.getWorld().spawn(player.getLocation(), Wolf.class);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void die() {
        server.getPluginManager().callEvent(new EntityDeathEvent(wolf, new ArrayList<>()));
    }

    private void click() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
                player.getInventory().getItemInMainHand(), player.getWorld().getBlockAt(5, 4, 5), BlockFace.UP,
                EquipmentSlot.HAND));
    }

    @Test
    void theDogComesBack() {
        wolf.setOwner(player);
        wolf.setTamed(true);
        wolf.setCustomName("Balu");
        wolf.setCollarColor(DyeColor.BLUE);
        die();
        wolf.remove();
        player.nextMessage();
        assertEquals("§bCollar of Balu", player.getInventory().getItemInMainHand().getItemMeta().getDisplayName());
        click();
        assertEquals("§cHold a golden apple in your other hand.", player.nextMessage());
        player.getInventory().setItemInOffHand(new ItemStack(Material.GOLDEN_APPLE));
        click();
        assertEquals("§aWelcome back!", player.nextMessage());
        Wolf back = player.getWorld().getEntitiesByClass(Wolf.class).stream().filter(dog -> !dog.isDead()).findFirst()
                .orElseThrow();
        assertEquals("Balu", back.getCustomName());
        assertEquals(DyeColor.BLUE, back.getCollarColor());
        assertEquals(player, back.getOwner());
    }

    @Test
    void wildWolvesHaveNoCollar() {
        die();
        assertNull(player.nextMessage());
    }
}
