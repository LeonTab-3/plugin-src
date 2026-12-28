package com.leontab.carry;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Wolf;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CarryPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Entity sheep;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        CarryPlugin plugin = MockBukkit.load(CarryPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "carry.use", true);
        player.setSneaking(true);
        sheep = player.getWorld().spawnEntity(player.getLocation(), EntityType.SHEEP);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click(Entity entity) {
        server.getPluginManager().callEvent(new PlayerInteractEntityEvent(player, entity));
    }

    private void click(Block block) {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, null, block,
                BlockFace.UP, EquipmentSlot.HAND));
    }

    @Test
    void animalsCanBeMoved() {
        click(sheep);
        assertEquals(List.of(sheep), player.getPassengers());
        Block ground = player.getWorld().getBlockAt(20, 4, 20);
        ground.setType(Material.STONE);
        click(ground);
        assertTrue(player.getPassengers().isEmpty());
        assertEquals(20, sheep.getLocation().getBlockX());
        assertEquals(5, sheep.getLocation().getBlockY());
    }

    @Test
    void theHandHasToBeEmpty() {
        player.getInventory().setItemInMainHand(new ItemStack(Material.WHEAT));
        click(sheep);
        assertTrue(player.getPassengers().isEmpty());
    }

    @Test
    void onlyOneAnimalAtATime() {
        click(sheep);
        click(player.getWorld().spawnEntity(player.getLocation(), EntityType.PIG));
        assertEquals(List.of(sheep), player.getPassengers());
    }

    @Test
    void otherPeoplesPetsStay() {
        Wolf wolf = (Wolf) player.getWorld().spawnEntity(player.getLocation(), EntityType.WOLF);
        wolf.setOwner(server.addPlayer("Owner"));
        click(wolf);
        assertTrue(player.getPassengers().isEmpty());
    }

    @Test
    void theAnimalStaysWhenThePlayerLeaves() {
        click(sheep);
        player.disconnect();
        assertFalse(sheep.isInsideVehicle());
        assertTrue(sheep.isValid());
    }
}
