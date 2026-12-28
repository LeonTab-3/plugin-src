package com.leontab.lottery;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LotteryPluginTest {

    private ServerMock server;
    private LotteryPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LotteryPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        alice.getInventory().addItem(new ItemStack(Material.DIAMOND, 50));
        bob.getInventory().addItem(new ItemStack(Material.DIAMOND, 50));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private static int diamonds(PlayerMock player) {
        int count = 0;
        for (ItemStack item : player.getInventory().getStorageContents()) {
            if (item != null && item.getType() == Material.DIAMOND) {
                count += item.getAmount();
            }
        }
        return count;
    }

    @Test
    void winnerGetsTheWholePot() {
        alice.performCommand("lottery buy 10");
        bob.performCommand("lottery buy 5");
        assertEquals(15, plugin.getPot());
        assertTrue(plugin.draw());
        assertEquals(100, diamonds(alice) + diamonds(bob));
        assertTrue(diamonds(alice) == 55 || diamonds(bob) == 60);
        assertEquals(0, plugin.getPot());
    }

    @Test
    void oneParticipantIsNotEnough() {
        alice.performCommand("lottery buy 10");
        assertFalse(plugin.draw());
        assertEquals(10, plugin.getPot());
    }

    @Test
    void numberOfTicketsIsLimited() {
        alice.performCommand("lottery buy 30");
        alice.performCommand("lottery buy 3");
        alice.performCommand("lottery buy -3");
        alice.performCommand("lottery buy 2147483647");
        assertEquals(30, plugin.getPot());
        assertEquals(20, diamonds(alice));
    }

    @Test
    void offlineWinnerIsPaidLater() {
        alice.performCommand("lottery buy 10");
        bob.performCommand("lottery buy 10");
        alice.disconnect();
        bob.disconnect();
        assertTrue(plugin.draw());
        // The prize must survive a restart
        server.getPluginManager().disablePlugin(plugin);
        server.getPluginManager().enablePlugin(plugin);
        alice.reconnect();
        bob.reconnect();
        assertEquals(100, diamonds(alice) + diamonds(bob));
    }
}
