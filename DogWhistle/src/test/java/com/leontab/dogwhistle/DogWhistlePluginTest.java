package com.leontab.dogwhistle;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Wolf;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DogWhistlePluginTest {

    private ServerMock server;
    private DogWhistlePlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DogWhistlePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "dogwhistle.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyOwnPetsCome() {
        Wolf own = player.getWorld().spawn(player.getLocation().add(30, 0, 0), Wolf.class);
        Wolf wild = player.getWorld().spawn(player.getLocation().add(30, 0, 0), Wolf.class);
        own.setOwner(player);
        own.setTamed(true);
        assertEquals(1, plugin.call(player));
        assertEquals(player.getLocation().getX(), own.getLocation().getX());
        assertNotEquals(player.getLocation().getX(), wild.getLocation().getX());
        assertFalse(own.isSitting());
    }

    @Test
    void sneakingLetsThemSit() {
        Wolf own = player.getWorld().spawn(player.getLocation().add(30, 0, 0), Wolf.class);
        own.setOwner(player);
        own.setTamed(true);
        player.performCommand("dogwhistle");
        player.nextMessage();
        player.setSneaking(true);
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItem(0), null, BlockFace.SELF, EquipmentSlot.HAND));
        assertEquals("§aAll pets sit down.", player.nextMessage());
        assertTrue(own.isSitting());
    }
}
