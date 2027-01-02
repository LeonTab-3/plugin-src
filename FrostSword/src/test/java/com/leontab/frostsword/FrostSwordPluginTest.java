package com.leontab.frostsword;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FrostSwordPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        FrostSwordPlugin plugin = MockBukkit.load(FrostSwordPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "frostsword.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void enemiesGetSlowerAndFreeze() {
        LivingEntity zombie = (LivingEntity) player.getWorld().spawnEntity(player.getLocation(), EntityType.ZOMBIE);
        player.performCommand("frostsword");
        player.getInventory().setHeldItemSlot(0);
        int[] expected = {0, 1, 2, 9, 0};
        for (int level : expected) {
            zombie.removePotionEffect(PotionEffectType.SLOW);
            server.getPluginManager().callEvent(new EntityDamageByEntityEvent(player, zombie,
                    EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5));
            assertEquals(level, zombie.getPotionEffect(PotionEffectType.SLOW).getAmplifier());
        }
    }

    @Test
    void usualSwordsDoNotFreeze() {
        LivingEntity zombie = (LivingEntity) player.getWorld().spawnEntity(player.getLocation(), EntityType.ZOMBIE);
        player.getInventory().setItemInMainHand(new ItemStack(Material.DIAMOND_SWORD));
        server.getPluginManager().callEvent(new EntityDamageByEntityEvent(player, zombie,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5));
        assertFalse(zombie.hasPotionEffect(PotionEffectType.SLOW));
    }
}
