package com.leontab.shieldbash;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShieldBashPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock victim;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(ShieldBashPlugin.class);
        player = server.addPlayer("Player");
        victim = server.addPlayer();
        victim.setLocation(player.getLocation().add(0, 0, 2));
        player.getInventory().setItemInMainHand(new ItemStack(Material.SHIELD));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void hit() {
        server.getPluginManager().callEvent(new EntityDamageByEntityEvent(player, victim,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1));
        server.getScheduler().performOneTick();
    }

    @Test
    void theVictimFliesAway() {
        hit();
        assertEquals(1.2, victim.getVelocity().getZ(), 0.01);
        assertEquals(5, ((Damageable) player.getInventory().getItemInMainHand().getItemMeta()).getDamage());
        hit();
        assertTrue(player.nextMessage().startsWith("§cWait "));
    }

    @Test
    void swordsDoNotPush() {
        player.getInventory().setItemInMainHand(new ItemStack(Material.IRON_SWORD));
        hit();
        assertEquals(0, victim.getVelocity().getZ(), 0.01);
    }
}
