package com.leontab.swapstick;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SwapStickPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        SwapStickPlugin plugin = MockBukkit.load(SwapStickPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "swapstick.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void bothSwapPlaces() {
        PlayerMock other = server.addPlayer();
        Location one = new Location(player.getWorld(), 1, 5, 0);
        Location two = new Location(player.getWorld(), 4, 5, 0);
        player.teleport(one);
        other.teleport(two);
        player.performCommand("swapstick");
        player.getInventory().setHeldItemSlot(0);
        for (int i = 0; i < 2; i++) {
            // The second hit comes too early
            server.getPluginManager().callEvent(new EntityDamageByEntityEvent(player, other,
                    EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1));
            assertEquals(two, player.getLocation());
            assertEquals(one, other.getLocation());
        }
    }

    @Test
    void usualSticksHurt() {
        PlayerMock other = server.addPlayer();
        other.teleport(new Location(player.getWorld(), 4, 5, 0));
        player.getInventory().setItemInMainHand(new ItemStack(Material.STICK));
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(player, other,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1);
        server.getPluginManager().callEvent(event);
        assertFalse(event.isCancelled());
        assertEquals(4, other.getLocation().getX());
    }
}
