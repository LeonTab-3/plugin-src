package com.leontab.fishingcontest;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.FishHook;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FishingContestPluginTest {

    private static final int TEN_MINUTES = 10 * 60 * 20;

    private ServerMock server;
    private FishingContestPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(FishingContestPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        alice.setOp(true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void fish(PlayerMock player, Material caught) {
        server.getPluginManager().callEvent(new PlayerFishEvent(player,
                player.getWorld().dropItem(player.getLocation(), new ItemStack(caught)), (FishHook) null,
                PlayerFishEvent.State.CAUGHT_FISH));
    }

    private static boolean isWinner(PlayerMock player) {
        return player.getInventory().contains(Material.DIAMOND, 5);
    }

    @Test
    void theHeaviestFishWins() {
        alice.performCommand("fishing start");
        plugin.weigh(alice, 3000);
        plugin.weigh(bob, 5000);
        plugin.weigh(bob, 100);
        server.getScheduler().performTicks(TEN_MINUTES);
        assertFalse(plugin.isRunning());
        assertTrue(isWinner(bob));
        assertFalse(isWinner(alice));
    }

    @Test
    void onlyFishCount() {
        alice.performCommand("fishing start");
        fish(alice, Material.LEATHER_BOOTS);
        fish(bob, Material.COD);
        server.getScheduler().performTicks(TEN_MINUTES);
        assertTrue(isWinner(bob));
        assertFalse(isWinner(alice));
    }

    @Test
    void winnersHaveToBeThere() {
        alice.performCommand("fishing start");
        plugin.weigh(alice, 3000);
        plugin.weigh(bob, 5000);
        bob.disconnect();
        server.getScheduler().performTicks(TEN_MINUTES);
        assertTrue(isWinner(alice));
    }

    @Test
    void stoppedContestsHaveNoWinner() {
        alice.performCommand("fishing start");
        plugin.weigh(alice, 3000);
        alice.performCommand("fishing stop");
        server.getScheduler().performTicks(TEN_MINUTES);
        assertFalse(isWinner(alice));
    }
}
