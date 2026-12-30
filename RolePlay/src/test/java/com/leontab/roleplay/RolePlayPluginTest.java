package com.leontab.roleplay;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RolePlayPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(RolePlayPlugin.class);
        player = server.addPlayer("Player");
        friend = server.addPlayer("Friend");
        friend.setLocation(player.getLocation().add(10, 0, 0));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void whispersAreOnlyHeardNearby() {
        player.performCommand("act opens the door");
        assertEquals("§d* Player opens the door", friend.nextMessage());
        player.performCommand("whisperto psst");
        assertNull(friend.nextMessage());
        friend.setLocation(player.getLocation().add(2, 0, 0));
        player.performCommand("whisperto psst");
        assertEquals("§7§oPlayer whispers: psst", friend.nextMessage());
    }

    @Test
    void anAttemptWorksOrFails() {
        player.performCommand("attempt jump over the river");
        String text = player.nextMessage();
        assertTrue(text.endsWith("§ait works") || text.endsWith("§cit fails"), text);
    }
}
