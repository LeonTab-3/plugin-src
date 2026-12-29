package com.leontab.mobcatcher;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Cow;
import org.bukkit.entity.Entity;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MobCatcherPluginTest {

    private ServerMock server;
    private MobCatcherPlugin plugin;
    private PlayerMock player;
    private Cow cow;
    private final List<Location> spawned = new ArrayList<>();
    private boolean spawnWorks = true;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MobCatcherPlugin.class);
        // MockBukkit cannot save entities
        plugin.save = entity -> new byte[] {1, 2, 3};
        plugin.spawn = (data, place) -> {
            assertArrayEquals(new byte[] {1, 2, 3}, data);
            if (spawnWorks) {
                spawned.add(place);
            }
            return spawnWorks;
        };
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "mobcatcher.use", true);
        player.getInventory().setItemInMainHand(plugin.createBall());
        cow = player.getWorld().spawn(player.getLocation(), Cow.class);
        cow.setPersistent(true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click(Entity entity) {
        server.getPluginManager().callEvent(new PlayerInteractEntityEvent(player, entity, EquipmentSlot.HAND));
    }

    private void click(Block block) {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK,
                player.getInventory().getItemInMainHand(), block, BlockFace.UP, EquipmentSlot.HAND));
    }

    private ItemStack hand() {
        return player.getInventory().getItemInMainHand();
    }

    @Test
    void aMobGoesInAndComesOut() {
        click(cow);
        assertFalse(cow.isValid());
        assertTrue(plugin.isFull(hand()));
        click(player.getWorld().getBlockAt(5, 4, 5));
        assertEquals(1, spawned.size());
        assertEquals(5, spawned.get(0).getBlockY());
        assertEquals(plugin.createBall(), hand());
    }

    @Test
    void nothingIsLostWhenItCannotComeOut() {
        click(cow);
        spawnWorks = false;
        click(player.getWorld().getBlockAt(5, 4, 5));
        assertTrue(plugin.isFull(hand()));
        spawnWorks = true;
        click(player.getWorld().getBlockAt(5, 2, 5)); // Under the ground
        assertTrue(plugin.isFull(hand()));
        assertTrue(spawned.isEmpty());
    }

    @Test
    void onlyOneMobFitsInABall() {
        click(cow);
        Cow other = player.getWorld().spawn(player.getLocation(), Cow.class);
        other.setPersistent(true);
        click(other);
        assertTrue(other.isValid());
    }

    @Test
    void someMobsCannotBeCaught() {
        cow.setPersistent(false);
        click(cow);
        assertTrue(cow.isValid());
        cow.setPersistent(true);
        plugin.save = entity -> new byte[20_000];
        click(cow);
        assertTrue(cow.isValid());
        player.getInventory().setItemInMainHand(new ItemStack(Material.FIREWORK_STAR));
        click(cow);
        assertTrue(cow.isValid());
    }
}
