package com.leontab.bounty;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BountyPluginTest {

    private ServerMock server;
    private PlayerMock payer;
    private PlayerMock target;
    private PlayerMock hunter;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(BountyPlugin.class);
        payer = server.addPlayer("Payer");
        target = server.addPlayer("Target");
        hunter = server.addPlayer("Hunter");
        payer.getInventory().addItem(new ItemStack(Material.DIAMOND, 64), new ItemStack(Material.DIAMOND, 36));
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

    private void kill(PlayerMock victim, PlayerMock killer) {
        victim.setKiller(killer);
        victim.setHealth(0);
    }

    @Test
    void killerGetsTheWholeBountyOnce() {
        payer.performCommand("bounty Target 70");
        payer.performCommand("bounty Target 10");
        assertEquals(20, diamonds(payer));

        kill(target, hunter);
        assertEquals(80, diamonds(hunter));

        target.setHealth(20);
        kill(target, hunter);
        assertEquals(80, diamonds(hunter));
    }

    @Test
    void wrongAmountsCostNothing() {
        payer.performCommand("bounty Target 101");
        payer.performCommand("bounty Target 0");
        payer.performCommand("bounty Target -5");
        payer.performCommand("bounty Target many");
        payer.performCommand("bounty Payer 5");
        payer.performCommand("bounty Nobody 5");
        assertEquals(100, diamonds(payer));
        kill(target, hunter);
        assertEquals(0, diamonds(hunter));
    }

    @Test
    void bountyStaysWhenNobodyKilledTheTarget() {
        payer.performCommand("bounty Target 5");
        target.setHealth(0);
        target.setHealth(20);
        kill(target, hunter);
        assertEquals(5, diamonds(hunter));
    }
}
