package com.leontab.bossfight;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.LivingEntityMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BossFightPluginTest {

    private ServerMock server;
    private BossFightPlugin plugin;
    private PlayerMock admin;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BossFightPlugin.class);
        admin = server.addPlayer("Admin");
        admin.setOp(true);
        admin.performCommand("boss spawn");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void hitBoss(PlayerMock player, double damage) {
        ((LivingEntityMock) plugin.getBoss()).simulateDamage(damage, player);
    }

    @Test
    void rewardsDependOnTheDamage() {
        PlayerMock helper = server.addPlayer("Helper");
        PlayerMock lazy = server.addPlayer("Lazy");
        hitBoss(lazy, 3);
        hitBoss(helper, 97);
        hitBoss(admin, 500);

        assertNull(plugin.getBoss());
        assertTrue(admin.getInventory().contains(Material.NETHERITE_INGOT));
        assertTrue(admin.getInventory().contains(Material.DIAMOND, 4));
        assertFalse(helper.getInventory().contains(Material.NETHERITE_INGOT));
        assertTrue(helper.getInventory().contains(Material.DIAMOND, 4));
        assertFalse(lazy.getInventory().contains(Material.DIAMOND));
    }

    @Test
    void servantsAppearWhenTheBossIsHurtAndLeaveWithIt() {
        hitBoss(admin, 110);
        server.getScheduler().performTicks(20);
        assertEquals(4, countServants());
        hitBoss(admin, 100);
        server.getScheduler().performTicks(20);
        assertEquals(8, countServants());
        admin.performCommand("boss stop");
        assertEquals(0, countServants());
    }

    private long countServants() {
        return admin.getWorld().getEntitiesByClass(Zombie.class).stream().filter(Zombie::isValid).count();
    }

    @Test
    void bossLeavesAfterAWhile() {
        server.getScheduler().performTicks(15 * 60 * 20);
        assertNull(plugin.getBoss());
        assertFalse(admin.getInventory().contains(Material.DIAMOND));
    }

    @Test
    void theBossLeavesItemsOnTheGround() {
        Item sword = admin.getWorld().dropItem(admin.getLocation(), new ItemStack(Material.DIAMOND_SWORD));
        EntityPickupItemEvent event = new EntityPickupItemEvent(plugin.getBoss(), sword, 0);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
    }
}
