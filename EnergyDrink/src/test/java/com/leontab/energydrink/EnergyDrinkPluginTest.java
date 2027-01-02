package com.leontab.energydrink;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnergyDrinkPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        EnergyDrinkPlugin plugin = MockBukkit.load(EnergyDrinkPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "energydrink.give", true);
        player.performCommand("energydrink");
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void drink(ItemStack item) {
        server.getPluginManager().callEvent(new PlayerItemConsumeEvent(player, item, EquipmentSlot.HAND));
    }

    @Test
    void theDrinkMakesFast() {
        drink(new ItemStack(Material.HONEY_BOTTLE));
        assertFalse(player.hasPotionEffect(PotionEffectType.SPEED));
        drink(player.getInventory().getItem(0));
        assertTrue(player.hasPotionEffect(PotionEffectType.SPEED));
        player.removePotionEffect(PotionEffectType.SPEED);
        server.getScheduler().performTicks(610);
        assertEquals("§7You are tired now.", player.nextMessage());
        assertTrue(player.hasPotionEffect(PotionEffectType.SLOW));
    }

    @Test
    void anotherDrinkKeepsAwake() {
        drink(player.getInventory().getItem(0));
        server.getScheduler().performTicks(300);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 10_000, 1));
        server.getScheduler().performTicks(310);
        assertNull(player.nextMessage());
        assertFalse(player.hasPotionEffect(PotionEffectType.SLOW));
    }
}
