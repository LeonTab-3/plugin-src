package com.leontab.watergun;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Blaze;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WaterGunPluginTest {

    private ServerMock server;
    private WaterGunPlugin plugin;
    private PlayerMock player;
    private Block fire;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(WaterGunPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "watergun.give", true);
        player.performCommand("watergun");
        player.nextMessage();
        player.setLocation(new Location(player.getWorld(), 0.5, 5, 0.5, 0, 0));
        fire = player.getWorld().getBlockAt(0, 6, 4);
        fire.setType(Material.FIRE);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String click() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItemInMainHand(), null, BlockFace.SELF, EquipmentSlot.HAND));
        return player.nextMessage();
    }

    @Test
    void waterPutsOutFire() {
        click();
        assertEquals(Material.AIR, fire.getType());
        assertEquals("§b29 of 30 shots", player.getInventory().getItemInMainHand().getItemMeta().getLore().get(0));
    }

    @Test
    void itHasToBeFilled() {
        plugin.getConfig().set("shots", 1);
        assertNull(click());
        assertEquals("§cThe water gun is empty. Stand in water to fill it.", click());
        player.getLocation().getBlock().setType(Material.WATER);
        assertNull(click());
        player.getLocation().getBlock().setType(Material.AIR);
        assertNull(click());
        assertNotNull(click());
    }

    @Test
    void blazesHateWater() {
        Blaze blaze = player.getWorld().spawn(new Location(player.getWorld(), 0.5, 6, 3), Blaze.class);
        double before = blaze.getHealth();
        click();
        assertEquals(before - 3, blaze.getHealth());
    }
}
