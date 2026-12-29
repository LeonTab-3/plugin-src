package com.leontab.flytime;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FlyTimePluginTest {

    private ServerMock server;
    private FlyTimePlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(FlyTimePlugin.class);
        player = server.addPlayer("Player");
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 5));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void waitSeconds(int seconds) {
        server.getScheduler().performTicks(seconds * 20L);
    }

    @Test
    void timeIsBoughtAndUsedUp() {
        player.performCommand("fly");
        assertFalse(player.getAllowFlight());
        player.performCommand("fly buy 2");
        assertTrue(player.getInventory().contains(Material.DIAMOND, 3));
        player.performCommand("fly");
        assertTrue(player.getAllowFlight());
        waitSeconds(239);
        assertTrue(player.getAllowFlight());
        waitSeconds(1);
        assertFalse(player.getAllowFlight());
        assertEquals(0, plugin.secondsLeft(player));
    }

    @Test
    void timeStopsWhileFlyingIsOff() {
        player.performCommand("fly buy 1");
        waitSeconds(50);
        assertEquals(120, plugin.secondsLeft(player));
        player.performCommand("fly");
        waitSeconds(10);
        player.performCommand("fly");
        waitSeconds(10);
        assertEquals(110, plugin.secondsLeft(player));
        assertFalse(player.getAllowFlight());
    }

    @Test
    void fightsEndTheFlight() {
        player.performCommand("fly buy 1");
        player.performCommand("fly");
        server.getPluginManager().callEvent(new EntityDamageByEntityEvent(server.addPlayer("Other"), player,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1));
        assertFalse(player.getAllowFlight());
        assertEquals(120, plugin.secondsLeft(player));
    }

    @Test
    void wrongAmountsCostNothing() {
        for (String amount : new String[]{"0", "-1", "6", "many"}) {
            player.performCommand("fly buy " + amount);
        }
        assertEquals(0, plugin.secondsLeft(player));
        assertTrue(player.getInventory().contains(Material.DIAMOND, 5));
    }

    @Test
    void timeDoesNotGoOnWithoutTheFlight() {
        player.performCommand("fly buy 1");
        player.performCommand("fly");
        player.setGameMode(GameMode.CREATIVE);
        player.setAllowFlight(true);
        waitSeconds(10);
        assertEquals(120, plugin.secondsLeft(player));
        // The server does this when the game mode changes
        player.setGameMode(GameMode.SURVIVAL);
        player.setAllowFlight(false);
        waitSeconds(10);
        assertEquals(120, plugin.secondsLeft(player));
        player.performCommand("fly");
        assertTrue(player.getAllowFlight());
    }
}
