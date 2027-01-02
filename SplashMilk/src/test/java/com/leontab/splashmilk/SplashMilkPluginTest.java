package com.leontab.splashmilk;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SplashMilkPluginTest {

    private ServerMock server;
    private SplashMilkPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SplashMilkPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "splashmilk.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void effectsAreGone() {
        player.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 200, 0));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 200, 0));
        assertEquals(0, plugin.clean(player.getLocation().add(20, 0, 0)));
        assertEquals(2, player.getActivePotionEffects().size());
        assertEquals(1, plugin.clean(player.getLocation()));
        assertEquals(0, player.getActivePotionEffects().size());
    }

    @Test
    void animalsAreCleanedToo() {
        LivingEntity cow = (LivingEntity) player.getWorld().spawnEntity(player.getLocation(), EntityType.COW);
        cow.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 200, 0));
        plugin.getConfig().set("radius", -5);
        assertEquals(2, plugin.clean(player.getLocation()));
        assertTrue(cow.getActivePotionEffects().isEmpty());
    }
}
