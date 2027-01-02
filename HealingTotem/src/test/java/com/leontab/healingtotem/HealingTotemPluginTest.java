package com.leontab.healingtotem;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HealingTotemPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        HealingTotemPlugin plugin = MockBukkit.load(HealingTotemPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "healingtotem.give", true);
        player.performCommand("healingtotem");
        player.setHealth(10);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void itHealsForAWhile() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItemInMainHand(), null, BlockFace.SELF, EquipmentSlot.HAND));
        assertFalse(player.getInventory().contains(Material.NETHER_STAR));
        server.getScheduler().performTicks(65);
        assertEquals(14, player.getHealth());
        server.getScheduler().performTicks(30 * 20);
        assertEquals(20, player.getHealth());
        assertTrue(player.getWorld().getEntitiesByClass(ArmorStand.class).stream().allMatch(Entity::isDead));
    }

    @Test
    void onlyPlayersNearbyAreHealed() {
        PlayerMock far = server.addPlayer("Far");
        far.setLocation(player.getLocation().add(50, 0, 0));
        far.setHealth(10);
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItemInMainHand(), null, BlockFace.SELF, EquipmentSlot.HAND));
        server.getScheduler().performTicks(65);
        assertEquals(10, far.getHealth());
    }
}
