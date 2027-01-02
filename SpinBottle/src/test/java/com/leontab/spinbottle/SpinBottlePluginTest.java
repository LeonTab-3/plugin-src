package com.leontab.spinbottle;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpinBottlePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(SpinBottlePlugin.class);
        player = server.addPlayer("Player");
        friend = server.addPlayer("Friend");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void itPointsAtSomebody() {
        player.performCommand("spinbottle");
        assertEquals("§cAt least two others have to be near you.", player.nextMessage());
        server.addPlayer("Third");
        player.performCommand("spinbottle");
        player.performCommand("spinbottle"); // Already spinning
        server.getScheduler().performTicks(80);
        assertTrue(friend.nextMessage().startsWith("§6The bottle points at "));
        assertNull(friend.nextMessage());
    }

    @Test
    void farPlayersDoNotPlay() {
        PlayerMock third = server.addPlayer("Third");
        third.teleport(player.getLocation().add(50, 0, 0));
        player.performCommand("spinbottle");
        assertEquals("§cAt least two others have to be near you.", player.nextMessage());
        assertNull(third.nextMessage());
    }
}
