package com.leontab.counting;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CountingPluginTest {

    private ServerMock server;
    private CountingPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(CountingPlugin.class);
        player = server.addPlayer("Player");
        friend = server.addPlayer("Friend");
        plugin.count(player, 1);
        plugin.count(friend, 2);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void aWrongNumberRuinsIt() {
        plugin.count(player, 100); // Has nothing to do with it
        plugin.count(player, 4);
        assertEquals("§cPlayer wrote 4 instead of 3. Begin again with 1!", friend.nextMessage());
        friend.performCommand("counting");
        assertEquals("§eThe next number is 1. The record is 2.", friend.nextMessage());
    }

    @Test
    void nobodyCountsTwice() {
        plugin.count(friend, 3);
        assertEquals("§cFriend counted twice. Begin again with 1!", friend.nextMessage());
    }
}
