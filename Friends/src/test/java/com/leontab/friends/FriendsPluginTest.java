package com.leontab.friends;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.PlayerJoinEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FriendsPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(FriendsPlugin.class);
        player = server.addPlayer("Player");
        friend = server.addPlayer("Buddy");
        player.performCommand("friend add Buddy");
        player.nextMessage();
        friend.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void bothHaveToAgree() {
        friend.disconnect();
        assertNull(player.nextMessage());
        friend.reconnect();
        friend.performCommand("friend add player");
        assertEquals("§aYou and Player are friends now!", friend.nextMessage());
        assertEquals("§aYou and Buddy are friends now!", player.nextMessage());
        server.getPluginManager().callEvent(new PlayerJoinEvent(friend, ""));
        assertEquals("§bYour friend Buddy is online now.", player.nextMessage());
    }

    @Test
    void removingWorksForBoth() {
        friend.performCommand("friend add Player");
        friend.nextMessage();
        player.nextMessage();
        player.performCommand("friend remove buddy");
        assertEquals("§eYou are not friends anymore.", player.nextMessage());
        friend.performCommand("friend");
        assertEquals("§6Your friends (0):", friend.nextMessage());
        player.performCommand("friend remove buddy");
        assertEquals("§cThis player is not on your list.", player.nextMessage());
    }
}
