package com.leontab.trade;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class TradePluginTest {

    private static final int ALICE_BUTTON = 45;
    private static final int BOB_BUTTON = 53;

    private ServerMock server;
    private TradePlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(TradePlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        bob.setLocation(alice.getLocation());
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    // Alice gives a diamond, Bob gives 5 emeralds
    private Inventory startTrade() {
        alice.performCommand("trade Bob");
        bob.performCommand("trade Alice");
        Inventory window = alice.getOpenInventory().getTopInventory();
        window.setItem(0, new ItemStack(Material.DIAMOND));
        window.setItem(5, new ItemStack(Material.EMERALD, 5));
        return window;
    }

    private static boolean has(PlayerMock player, Material material) {
        return player.getInventory().contains(material);
    }

    private void assertNothingSwapped() {
        assertTrue(has(alice, Material.DIAMOND));
        assertFalse(has(alice, Material.EMERALD));
        assertTrue(has(bob, Material.EMERALD));
        assertFalse(has(bob, Material.DIAMOND));
    }

    @Test
    void itemsAreSwappedWhenBothAgree() {
        startTrade();
        alice.simulateInventoryClick(ALICE_BUTTON);
        server.getScheduler().performOneTick();
        assertFalse(has(bob, Material.DIAMOND));
        bob.simulateInventoryClick(BOB_BUTTON);
        server.getScheduler().performOneTick();
        assertTrue(has(bob, Material.DIAMOND));
        assertTrue(alice.getInventory().contains(Material.EMERALD, 5));
        assertFalse(has(alice, Material.DIAMOND));
        assertFalse(has(bob, Material.EMERALD));
    }

    @Test
    void closingGivesEverythingBack() {
        startTrade();
        alice.simulateInventoryClick(ALICE_BUTTON);
        bob.closeInventory();
        server.getScheduler().performOneTick();
        assertNothingSwapped();
    }

    @Test
    void stoppingThePluginGivesEverythingBack() {
        startTrade();
        server.getPluginManager().disablePlugin(plugin);
        assertNothingSwapped();
    }

    @Test
    void changingItemsNeedsANewAgreement() {
        startTrade();
        alice.simulateInventoryClick(ALICE_BUTTON);
        assertFalse(bob.simulateInventoryClick(6).isCancelled());
        bob.simulateInventoryClick(BOB_BUTTON); // Too fast after the change
        server.getScheduler().performOneTick();
        plugin.clock = Clock.offset(Clock.systemUTC(), Duration.ofSeconds(3));
        bob.simulateInventoryClick(BOB_BUTTON);
        server.getScheduler().performOneTick();
        assertFalse(has(bob, Material.DIAMOND));
        alice.simulateInventoryClick(ALICE_BUTTON);
        server.getScheduler().performOneTick();
        assertTrue(has(bob, Material.DIAMOND));
    }

    @Test
    void nobodyTouchesTheOtherSide() {
        startTrade();
        assertTrue(bob.simulateInventoryClick(0).isCancelled());
        assertTrue(alice.simulateInventoryClick(5).isCancelled());
        assertTrue(alice.simulateInventoryClick(4).isCancelled());
        // The button of the other player does nothing
        alice.simulateInventoryClick(ALICE_BUTTON);
        alice.simulateInventoryClick(BOB_BUTTON);
        server.getScheduler().performOneTick();
        assertFalse(has(bob, Material.DIAMOND));
    }

    @Test
    void oldQuestionsExpire() {
        alice.performCommand("trade Bob");
        plugin.clock = Clock.offset(Clock.systemUTC(), Duration.ofSeconds(61));
        bob.performCommand("trade Alice");
        assertNull(alice.getOpenInventory().getTopInventory());
    }
}
