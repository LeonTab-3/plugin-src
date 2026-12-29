package com.leontab.coinflip;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class CoinFlipPluginTest {

    private CoinFlipPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        plugin = MockBukkit.load(CoinFlipPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        alice.getInventory().addItem(new ItemStack(Material.DIAMOND, 10));
        bob.getInventory().addItem(new ItemStack(Material.DIAMOND, 10));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private static int diamonds(PlayerMock player) {
        int count = 0;
        for (ItemStack item : player.getInventory().getStorageContents()) {
            count += item != null && item.getType() == Material.DIAMOND ? item.getAmount() : 0;
        }
        return count;
    }

    private void coinShows(boolean secondWins) {
        plugin.random = new Random() {
            @Override
            public boolean nextBoolean() {
                return secondWins;
            }
        };
    }

    @Test
    void theWinnerGetsBothBets() {
        coinShows(true);
        alice.performCommand("coinflip 4");
        assertEquals(6, diamonds(alice));
        bob.performCommand("coinflip accept Alice");
        assertEquals(6, diamonds(alice));
        assertEquals(14, diamonds(bob));
        bob.performCommand("coinflip accept Alice"); // The bet is over
        assertEquals(14, diamonds(bob));
    }

    @Test
    void cancellingGivesTheBetBack() {
        alice.performCommand("coinflip 4");
        alice.performCommand("coinflip cancel");
        alice.performCommand("coinflip cancel");
        assertEquals(10, diamonds(alice));
    }

    @Test
    void leavingGivesTheBetBack() {
        alice.performCommand("coinflip 4");
        alice.disconnect();
        assertEquals(10, diamonds(alice));
    }

    @Test
    void nobodyBetsMoreThanTheyHave() {
        alice.performCommand("coinflip 11");
        alice.performCommand("coinflip -5");
        assertEquals(10, diamonds(alice));
        alice.performCommand("coinflip 10");
        bob.getInventory().clear();
        bob.performCommand("coinflip accept Alice");
        assertEquals(0, diamonds(bob));
        alice.performCommand("coinflip accept Alice");
        assertEquals(0, diamonds(alice));
    }
}
