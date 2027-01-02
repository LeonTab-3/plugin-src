package com.leontab.pinlock;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PinLockPluginTest {

    private ServerMock server;
    private PinLockPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(PinLockPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void type(int... digits) {
        int[] slots = {40, 12, 13, 14, 21, 22, 23, 30, 31, 32};
        for (int digit : digits) {
            player.simulateInventoryClick(slots[digit]);
        }
        server.getScheduler().performOneTick();
    }

    private void joinAgain() {
        player.performCommand("pin set");
        type(1, 2, 3, 0);
        server.getPluginManager().callEvent(new PlayerJoinEvent(player, ""));
        server.getScheduler().performTicks(21);
        assertTrue(plugin.isLocked(player));
    }

    @Test
    void theRightPinOpensTheAccount() {
        joinAgain();
        type(1, 2, 3, 4);
        assertTrue(plugin.isLocked(player));
        type(1, 2, 3, 0);
        assertFalse(plugin.isLocked(player));
    }

    @Test
    void threeWrongPinsKick() {
        joinAgain();
        for (int i = 0; i < 3; i++) {
            assertTrue(player.isOnline());
            type(9, 9, 9, 9);
        }
        assertFalse(player.isOnline());
    }

    @Test
    void lockedPlayersCannotDoAnything() {
        joinAgain();
        PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(player, "/pin remove");
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
    }

    @Test
    void theSamePinLooksDifferentForEverybody() {
        assertNotEquals(PinLockPlugin.hash("1234", "a"), PinLockPlugin.hash("1234", "b"));
        assertEquals(PinLockPlugin.hash("1234", "a"), PinLockPlugin.hash("1234", "a"));
    }

    @Test
    void aFifthDigitIsIgnored() {
        player.performCommand("pin set");
        type(1, 2, 3, 0, 5);
        server.getPluginManager().callEvent(new PlayerJoinEvent(player, ""));
        server.getScheduler().performTicks(21);
        type(1, 2, 3, 0);
        assertFalse(plugin.isLocked(player));
    }

    @Test
    void twoFastClicksAreNotThree() {
        player.performCommand("pin set");
        type(1, 1);
        player.simulateInventoryClick(player.getOpenInventory(), ClickType.DOUBLE_CLICK, 12);
        type(2, 3);
        server.getPluginManager().callEvent(new PlayerJoinEvent(player, ""));
        server.getScheduler().performTicks(21);
        type(1, 1, 2, 3);
        assertFalse(plugin.isLocked(player));
    }

    @Test
    void lockedPlayersCannotClickEntities() {
        joinAgain();
        PlayerInteractEntityEvent event = new PlayerInteractEntityEvent(player, server.addPlayer("Guest"));
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
    }
}
