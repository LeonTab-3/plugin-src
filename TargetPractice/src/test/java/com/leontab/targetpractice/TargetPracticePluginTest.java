package com.leontab.targetpractice;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TargetPracticePluginTest {

    private ServerMock server;
    private TargetPracticePlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(TargetPracticePlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void tenHitsAreASeries() {
        for (int i = 0; i < 9; i++) {
            plugin.add(player, 10);
            player.nextMessage();
        }
        plugin.add(player, 15);
        assertEquals("§e15 points! §7(10 of 10)", player.nextMessage());
        assertEquals("§aYou have 105 of 150 points.", player.nextMessage());
        player.nextMessage();
        player.performCommand("targets");
        assertEquals("§6Your record: 105 of 150", player.nextMessage());
        plugin.add(player, 3);
        assertEquals("§e3 points! §7(1 of 10)", player.nextMessage());
    }

    @Test
    void everybodyHasAnOwnSeries() {
        PlayerMock friend = server.addPlayer("Friend");
        plugin.add(player, 10);
        plugin.add(friend, 4);
        assertEquals("§e4 points! §7(1 of 10)", friend.nextMessage());
        server.getPluginManager().callEvent(new PlayerQuitEvent(player, ""));
        player.nextMessage();
        plugin.add(player, 2);
        assertEquals("§e2 points! §7(1 of 10)", player.nextMessage());
    }
}
