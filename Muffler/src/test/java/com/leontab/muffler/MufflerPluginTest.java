package com.leontab.muffler;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.Cow;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MufflerPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Cow cow;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(MufflerPlugin.class);
        player = server.addPlayer("Player");
        cow = player.getWorld().spawn(player.getLocation(), Cow.class);
        player.setSneaking(true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click(Material hand) {
        player.getInventory().setItemInMainHand(new ItemStack(hand, 1));
        server.getPluginManager().callEvent(new PlayerInteractEntityEvent(player, cow, EquipmentSlot.HAND));
    }

    @Test
    void woolMakesItQuiet() {
        click(Material.SHEARS);
        assertNull(player.nextMessage());
        click(Material.BLUE_WOOL);
        assertTrue(cow.isSilent());
        assertEquals("§ePsst! It is quiet now.", player.nextMessage());
        click(Material.BLUE_WOOL);
        assertNull(player.nextMessage());
        click(Material.SHEARS);
        assertFalse(cow.isSilent());
    }

    @Test
    void withoutSneakingNothingHappens() {
        player.setSneaking(false);
        click(Material.RED_WOOL);
        assertFalse(cow.isSilent());
    }
}
