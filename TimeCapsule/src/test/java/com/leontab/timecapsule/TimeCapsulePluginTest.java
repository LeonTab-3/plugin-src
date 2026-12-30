package com.leontab.timecapsule;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimeCapsulePluginTest {

    private ServerMock server;
    private TimeCapsulePlugin plugin;
    private PlayerMock player;
    private long now;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(TimeCapsulePlugin.class);
        player = server.addPlayer("Player");
        now = System.currentTimeMillis();
        player.getInventory().setItemInMainHand(new ItemStack(Material.EMERALD, 12));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void nobodyOpensItEarlier() {
        player.performCommand("capsule 14d");
        assertEquals("§aBuried for 14d 0h.", player.nextMessage());
        assertTrue(player.getInventory().isEmpty());
        plugin.open(player, now + 13 * 86_400_000L);
        assertEquals("§cNo capsule is ready.", player.nextMessage());
        plugin.open(player, now + 15 * 86_400_000L);
        assertEquals("§aYou opened 1 capsule.", player.nextMessage());
        assertTrue(player.getInventory().contains(Material.EMERALD, 12));
        assertEquals(2, Diamonds.count(player));
    }

    @Test
    void wrongTimesAreExplained() {
        player.performCommand("capsule soon");
        assertTrue(player.nextMessage().startsWith("§cWrite the time like"));
        player.getInventory().setItemInMainHand(null);
        player.performCommand("capsule 1d");
        assertEquals("§cHold something in your hand.", player.nextMessage());
    }
}
