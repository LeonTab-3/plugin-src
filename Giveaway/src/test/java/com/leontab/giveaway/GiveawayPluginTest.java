package com.leontab.giveaway;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GiveawayPluginTest {

    private ServerMock server;
    private GiveawayPlugin plugin;
    private PlayerMock giver;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(GiveawayPlugin.class);
        giver = server.addPlayer("Giver");
        bob = server.addPlayer("Bob");
        giver.getInventory().setItemInMainHand(new ItemStack(Material.DIAMOND, 7));
        giver.performCommand("giveaway start");
        assertFalse(giver.getInventory().contains(Material.DIAMOND));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private static boolean hasPrize(PlayerMock player) {
        return player.getInventory().contains(Material.DIAMOND, 7);
    }

    @Test
    void somebodyWhoJoinedWins() {
        giver.performCommand("giveaway join");
        bob.performCommand("giveaway join");
        bob.performCommand("giveaway join");
        assertFalse(hasPrize(bob));
        server.getScheduler().performTicks(60 * 20);
        assertTrue(hasPrize(bob));
        assertFalse(hasPrize(giver));
    }

    @Test
    void theItemComesBackWhenNobodyJoins() {
        server.getScheduler().performTicks(60 * 20);
        assertTrue(hasPrize(giver));
    }

    @Test
    void theItemComesBackWhenTheGiverLeaves() {
        bob.performCommand("giveaway join");
        giver.disconnect();
        assertTrue(hasPrize(giver));
        server.getScheduler().performTicks(60 * 20);
        assertFalse(hasPrize(bob));
    }

    @Test
    void theItemComesBackWhenThePluginStops() {
        plugin.onDisable();
        assertTrue(hasPrize(giver));
    }

    @Test
    void onlyOneGiveawayAtATime() {
        bob.getInventory().setItemInMainHand(new ItemStack(Material.DIRT));
        bob.performCommand("giveaway start");
        assertTrue(bob.getInventory().contains(Material.DIRT));
    }
}
