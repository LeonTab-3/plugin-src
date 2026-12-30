package com.leontab.afkkick;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.event.player.PlayerMoveEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AfkKickPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        AfkKickPlugin plugin = MockBukkit.load(AfkKickPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void look(float yaw) {
        Location to = player.getLocation();
        to.setYaw(yaw);
        server.getPluginManager().callEvent(new PlayerMoveEvent(player, player.getLocation(), to));
    }

    @Test
    void lazyPlayersAreKicked() {
        server.getScheduler().performTicks(19 * 1200);
        assertEquals("§cAre you still there? Move, or you will be kicked in a minute.", player.nextMessage());
        assertTrue(player.isOnline());
        server.getScheduler().performTicks(1200);
        assertFalse(player.isOnline());
    }

    @Test
    void lookingAroundHelps() {
        server.getScheduler().performTicks(19 * 1200);
        look(50);
        server.getScheduler().performTicks(10 * 1200);
        assertTrue(player.isOnline());
    }
}
