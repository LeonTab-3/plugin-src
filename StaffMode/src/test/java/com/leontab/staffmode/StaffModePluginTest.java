package com.leontab.staffmode;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StaffModePluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        StaffModePlugin plugin = MockBukkit.load(StaffModePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "staffmode.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void everythingComesBack() {
        player.setGameMode(GameMode.SURVIVAL);
        player.getInventory().setItem(3, new ItemStack(Material.DIAMOND, 7));
        player.getInventory().setHelmet(new ItemStack(Material.IRON_HELMET));
        player.setHealth(8);
        player.setLevel(12);
        Location home = player.getLocation();
        player.performCommand("staffmode");
        assertTrue(player.getInventory().isEmpty());
        assertTrue(player.isFlying());
        player.setLocation(home.clone().add(500, 0, 0));
        player.performCommand("sm");
        assertEquals(7, player.getInventory().getItem(3).getAmount());
        assertEquals(Material.IRON_HELMET, player.getInventory().getHelmet().getType());
        assertEquals(8, player.getHealth());
        assertEquals(12, player.getLevel());
        assertEquals(home, player.getLocation());
        assertEquals(GameMode.SURVIVAL, player.getGameMode());
        assertFalse(player.getAllowFlight());
    }

    @Test
    void helpersCannotFight() {
        player.performCommand("staffmode");
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(player, server.addPlayer(),
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
    }
}
