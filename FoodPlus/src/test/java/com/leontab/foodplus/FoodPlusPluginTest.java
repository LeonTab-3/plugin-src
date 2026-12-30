package com.leontab.foodplus;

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

class FoodPlusPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(FoodPlusPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void effectsAreRead() {
        PotionEffect effect = FoodPlusPlugin.parse("SPEED 10 2");
        assertEquals(PotionEffectType.SPEED, effect.getType());
        assertEquals(200, effect.getDuration());
        assertEquals(1, effect.getAmplifier());
        assertNull(FoodPlusPlugin.parse("SPEED 10"));
        assertNull(FoodPlusPlugin.parse("NOTHING 10 1"));
    }

    @Test
    void eatingGivesTheEffect() {
        server.getPluginManager().callEvent(new PlayerItemConsumeEvent(player, new ItemStack(Material.BREAD),
                EquipmentSlot.HAND));
        assertEquals(0, player.getActivePotionEffects().size());
        server.getPluginManager().callEvent(new PlayerItemConsumeEvent(player, new ItemStack(Material.RABBIT_STEW),
                EquipmentSlot.HAND));
        assertTrue(player.hasPotionEffect(PotionEffectType.JUMP));
    }
}
