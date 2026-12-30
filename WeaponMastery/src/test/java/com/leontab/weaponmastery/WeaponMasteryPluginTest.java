package com.leontab.weaponmastery;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WeaponMasteryPluginTest {

    private ServerMock server;
    private WeaponMasteryPlugin plugin;
    private PlayerMock player;
    private PlayerMock victim;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(WeaponMasteryPlugin.class);
        player = server.addPlayer("Player");
        victim = server.addPlayer("Victim");
        player.getInventory().setItemInMainHand(new ItemStack(Material.STONE_AXE));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private double hit(double damage) {
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(player, victim,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, damage);
        server.getPluginManager().callEvent(event);
        return event.getDamage();
    }

    @Test
    void levelsNeedMoreAndMore() {
        assertEquals(0, plugin.level(199));
        assertEquals(1, plugin.level(200));
        assertEquals(1, plugin.level(799));
        assertEquals(2, plugin.level(800));
        assertEquals(10, plugin.level(1_000_000));
    }

    @Test
    void whoTrainsHitsHarder() {
        for (int i = 0; i < 10; i++) {
            assertEquals(50, hit(50), 0.001); // Only 20 count
        }
        assertEquals("§6Your axe level is 1 now!", player.nextMessage());
        assertEquals(51, hit(50), 0.001);
        player.performCommand("mastery");
        assertEquals("§6sword§f level 0§7 (0 of 200)", player.nextMessage());
        assertEquals("§6axe§f level 1§7 (220 of 800)", player.nextMessage());
    }

    @Test
    void aFistIsNoWeapon() {
        player.getInventory().setItemInMainHand(null);
        assertNull(WeaponMasteryPlugin.kind(player, player));
    }
}
