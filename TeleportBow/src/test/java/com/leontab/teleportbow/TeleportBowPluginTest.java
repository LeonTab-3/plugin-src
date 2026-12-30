package com.leontab.teleportbow;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Snowball;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TeleportBowPluginTest {

    private ServerMock server;
    private TeleportBowPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(TeleportBowPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "teleportbow.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    /** The kind of projectile is not important for the plugin. */
    private Snowball shoot() {
        player.performCommand("teleportbow");
        Location place = new Location(player.getWorld(), 30, 9, 0);
        Snowball arrow = (Snowball) player.getWorld().spawnEntity(place, EntityType.SNOWBALL);
        arrow.setShooter(player);
        server.getPluginManager().callEvent(new EntityShootBowEvent(player, player.getInventory().getItem(0),
                new ItemStack(Material.ARROW), arrow, EquipmentSlot.HAND, 1, true));
        server.getPluginManager().callEvent(new ProjectileHitEvent(arrow, null,
                player.getWorld().getBlockAt(30, 8, 0), BlockFace.UP));
        return arrow;
    }

    @Test
    void thePlayerFollowsTheArrow() {
        player.teleport(new Location(player.getWorld(), 0, 5, 0));
        assertTrue(shoot().isDead());
        assertEquals(new Location(player.getWorld(), 30.5, 9, 0.5), player.getLocation());
    }

    @Test
    void sneakingShootsNormally() {
        player.teleport(new Location(player.getWorld(), 0, 5, 0));
        player.setSneaking(true);
        assertFalse(shoot().isDead());
        assertEquals(0, player.getLocation().getBlockX());
    }
}
