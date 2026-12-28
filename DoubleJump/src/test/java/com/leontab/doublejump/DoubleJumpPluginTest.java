package com.leontab.doublejump;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DoubleJumpPluginTest {

    private ServerMock server;
    private DoubleJumpPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DoubleJumpPlugin.class);
        // MockBukkit does not know who stands on the ground
        player = new PlayerMock(server, "Player") {
            @Override
            public boolean isOnGround() {
                return true;
            }
        };
        server.addPlayer(player);
        player.addAttachment(plugin, "doublejump.use", true);
        player.setAllowFlight(false);
        server.getScheduler().performTicks(4);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean jump() {
        PlayerToggleFlightEvent event = new PlayerToggleFlightEvent(player, true);
        server.getPluginManager().callEvent(event);
        return event.isCancelled();
    }

    private boolean fall() {
        EntityDamageEvent event = new EntityDamageEvent(player, EntityDamageEvent.DamageCause.FALL, 5);
        server.getPluginManager().callEvent(event);
        return event.isCancelled();
    }

    @Test
    void theSecondJumpGoesUpAndHasACooldown() {
        assertTrue(player.getAllowFlight());
        assertTrue(jump());
        assertEquals(0.7, player.getVelocity().getY(), 0.001);
        assertFalse(player.getAllowFlight());
        server.getScheduler().performTicks(4);
        assertFalse(player.getAllowFlight());
    }

    @Test
    void onlyTheNextFallIsSafe() {
        assertFalse(fall());
        jump();
        assertTrue(fall());
        assertFalse(fall());
    }

    @Test
    void itCanBeTurnedOff() {
        player.performCommand("doublejump");
        server.getScheduler().performTicks(4);
        assertFalse(player.getAllowFlight());
        player.performCommand("doublejump");
        server.getScheduler().performTicks(4);
        assertTrue(player.getAllowFlight());
    }

    @Test
    void flyingFromOtherPluginsStays() {
        player.performCommand("doublejump");
        player.setAllowFlight(true);
        server.getScheduler().performTicks(4);
        assertTrue(player.getAllowFlight());
        assertFalse(jump());
    }
}
