package com.leontab.vampiresword;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VampireSwordPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        VampireSwordPlugin plugin = MockBukkit.load(VampireSwordPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "vampiresword.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void hitsHeal() {
        LivingEntity zombie = (LivingEntity) player.getWorld().spawnEntity(player.getLocation(), EntityType.ZOMBIE);
        player.performCommand("vampiresword");
        player.getInventory().setHeldItemSlot(0);
        player.setHealth(10);
        server.getPluginManager().callEvent(new EntityDamageByEntityEvent(player, zombie,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 10));
        assertEquals(12, player.getHealth(), 0.001);
        zombie.setHealth(5);
        server.getPluginManager().callEvent(new EntityDamageByEntityEvent(player, zombie,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1000));
        assertEquals(13, player.getHealth(), 0.001);
    }

    @Test
    void armorStandsHaveNoBlood() {
        LivingEntity stand = (LivingEntity) player.getWorld().spawnEntity(player.getLocation(), EntityType.ARMOR_STAND);
        player.performCommand("vampiresword");
        player.getInventory().setHeldItemSlot(0);
        player.setHealth(10);
        server.getPluginManager().callEvent(new EntityDamageByEntityEvent(player, stand,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 10));
        assertEquals(10, player.getHealth());
    }
}
