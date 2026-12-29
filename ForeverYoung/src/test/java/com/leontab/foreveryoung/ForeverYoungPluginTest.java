package com.leontab.foreveryoung;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Cow;
import org.bukkit.entity.EntityType;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ForeverYoungPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Cow cow;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ForeverYoungPlugin.class);
        player = server.addPlayer("Player");
        player.setGameMode(GameMode.SURVIVAL);
        player.getInventory().setItemInMainHand(new ItemStack(Material.POISONOUS_POTATO, 3));
        cow = (Cow) player.getWorld().spawnEntity(player.getLocation(), EntityType.COW);
        cow.setBaby();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void feed() {
        server.getPluginManager().callEvent(new PlayerInteractEntityEvent(player, cow, EquipmentSlot.HAND));
    }

    private int potatoes() {
        return player.getInventory().getItemInMainHand().getAmount();
    }

    @Test
    void aPotatoKeepsBabiesYoung() {
        feed();
        assertTrue(cow.getAgeLock());
        assertEquals(2, potatoes());
    }

    @Test
    void aSecondPotatoLetsThemGrow() {
        feed();
        feed();
        assertFalse(cow.getAgeLock());
        assertEquals(1, potatoes());
    }

    @Test
    void adultsDoNotEatIt() {
        cow.setAdult();
        feed();
        assertFalse(cow.getAgeLock());
        assertEquals(3, potatoes());
    }
}
