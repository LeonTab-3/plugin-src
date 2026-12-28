package com.leontab.lifesteal;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LifeStealPluginTest {

    private ServerMock server;
    private LifeStealPlugin plugin;
    private PlayerMock killer;
    private PlayerMock victim;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LifeStealPlugin.class);
        killer = server.addPlayer("Killer");
        victim = server.addPlayer("Victim");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void kill() {
        victim.setKiller(killer);
        victim.setHealth(0);
    }

    private void useHeldItem(PlayerMock player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        server.getPluginManager().callEvent(new PlayerInteractEvent(
                player, Action.RIGHT_CLICK_AIR, item, null, BlockFace.SELF, EquipmentSlot.HAND));
    }

    @Test
    void killMovesOneHeart() {
        kill();
        assertEquals(11, plugin.getHearts(killer));
        assertEquals(9, plugin.getHearts(victim));
        assertEquals(22, killer.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
    }

    @Test
    void lastHeartCannotBeStolen() {
        plugin.setHearts(victim, 1);
        kill();
        assertEquals(10, plugin.getHearts(killer));
        assertEquals(1, plugin.getHearts(victim));
    }

    @Test
    void fullKillerGetsTheHeartAsItem() {
        plugin.setHearts(killer, 20);
        kill();
        assertEquals(20, plugin.getHearts(killer));
        assertTrue(killer.getInventory().contains(Material.NETHER_STAR));
    }

    @Test
    void withdrawnHeartCanBeUsedOnce() {
        killer.performCommand("withdraw");
        assertEquals(9, plugin.getHearts(killer));

        killer.getInventory().setHeldItemSlot(killer.getInventory().first(Material.NETHER_STAR));
        useHeldItem(killer);
        assertEquals(10, plugin.getHearts(killer));
        assertFalse(killer.getInventory().contains(Material.NETHER_STAR));
    }

    @Test
    void normalNetherStarIsNoHeart() {
        killer.getInventory().setItemInMainHand(new ItemStack(Material.NETHER_STAR));
        useHeldItem(killer);
        assertEquals(10, plugin.getHearts(killer));
    }
}
