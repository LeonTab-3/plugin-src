package com.leontab.hotbarrows;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HotbarRowsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(HotbarRowsPlugin.class);
        player = server.addPlayer("Player");
        player.getInventory().setItem(2, new ItemStack(Material.STICK));
        player.getInventory().setItem(29, new ItemStack(Material.DIAMOND));
        player.setSneaking(true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private PlayerSwapHandItemsEvent press() {
        PlayerSwapHandItemsEvent event = new PlayerSwapHandItemsEvent(player, null, null);
        server.getPluginManager().callEvent(event);
        return event;
    }

    @Test
    void rowsMoveDown() {
        assertTrue(press().isCancelled());
        assertEquals(Material.DIAMOND, player.getInventory().getItem(2).getType());
        assertEquals(Material.STICK, player.getInventory().getItem(11).getType());
        assertNull(player.getInventory().getItem(29));
    }

    @Test
    void afterFourTimesAllIsBack() {
        for (int i = 0; i < 4; i++) {
            press();
        }
        assertEquals(Material.STICK, player.getInventory().getItem(2).getType());
        assertEquals(Material.DIAMOND, player.getInventory().getItem(29).getType());
    }

    @Test
    void theKeyStillSwapsHands() {
        player.setSneaking(false);
        assertFalse(press().isCancelled());
        player.setSneaking(true);
        player.performCommand("hotbarrows");
        assertFalse(press().isCancelled());
    }
}
