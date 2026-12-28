package com.leontab.thirst;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ThirstPluginTest {

    private ServerMock server;
    private ThirstPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ThirstPlugin.class);
        player = server.addPlayer("Player");
        player.setGameMode(GameMode.SURVIVAL);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void waitSeconds(int seconds) {
        server.getScheduler().performTicks(seconds * 20L);
    }

    private void drink(Material drink) {
        server.getPluginManager().callEvent(
                new PlayerItemConsumeEvent(player, new ItemStack(drink), EquipmentSlot.HAND));
    }

    @Test
    void playersGetThirsty() {
        waitSeconds(59);
        assertEquals(20, plugin.waterOf(player));
        waitSeconds(1);
        assertEquals(19, plugin.waterOf(player));
        waitSeconds(120);
        assertEquals(17, plugin.waterOf(player));
    }

    @Test
    void drinkingHelps() {
        plugin.setWater(player, 5);
        drink(Material.POTION);
        assertEquals(13, plugin.waterOf(player));
        drink(Material.BREAD);
        assertEquals(13, plugin.waterOf(player));
        drink(Material.POTION);
        assertEquals(20, plugin.waterOf(player));
    }

    @Test
    void thirstHurtsButDoesNotKill() {
        plugin.setWater(player, 0);
        waitSeconds(10);
        assertTrue(player.getHealth() < 20);
        waitSeconds(200);
        assertFalse(player.isDead());
        assertTrue(player.getHealth() <= 2);
    }

    @Test
    void creativePlayersAreNeverThirsty() {
        player.setGameMode(GameMode.CREATIVE);
        waitSeconds(300);
        assertEquals(20, plugin.waterOf(player));
    }
}
