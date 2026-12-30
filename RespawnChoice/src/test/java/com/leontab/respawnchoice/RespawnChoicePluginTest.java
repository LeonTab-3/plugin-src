package com.leontab.respawnchoice;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RespawnChoicePluginTest {

    private ServerMock server;
    private RespawnChoicePlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(RespawnChoicePlugin.class);
        player = server.addPlayer("Player");
        friend = server.addPlayer("Friend");
        friend.setLocation(player.getLocation().add(70, 0, 0));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void aFriendHasToAgree() {
        Choice choice = new Choice(plugin, player);
        choice.open(player);
        choice.click(player, Choice.FIRST_FRIEND, false);
        assertEquals("§eYou asked Friend.", player.nextMessage());
        assertNotEquals(friend.getLocation(), player.getLocation());
        server.getPluginManager().callEvent(new PlayerToggleSneakEvent(friend, true));
        assertEquals("§aYou are with Friend again.", player.nextMessage());
        assertEquals(friend.getLocation(), player.getLocation());
    }

    @Test
    void theSpawnAlwaysWorks() {
        Choice choice = new Choice(plugin, friend);
        choice.click(friend, Choice.BED, false); // There is none
        assertNotEquals(friend.getWorld().getSpawnLocation(), friend.getLocation());
        choice.click(friend, Choice.SPAWN, false);
        assertEquals(friend.getWorld().getSpawnLocation(), friend.getLocation());
    }
}
