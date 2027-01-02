package org.example.playtimereward.hook;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.entity.FishHook;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HookTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(Hook.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void reelIn(double x, double y, PlayerFishEvent.State state) {
        Location place = player.getLocation().clone().add(x, y, 0);
        FishHook hook = player.getWorld().spawn(place, FishHook.class);
        server.getPluginManager().callEvent(new PlayerFishEvent(player, null, hook, state));
    }

    @Test
    void theHookPullsThePlayer() {
        reelIn(6, 8, PlayerFishEvent.State.IN_GROUND);
        assertEquals(1.5, player.getVelocity().length(), 0.001);
        assertEquals(0.9, player.getVelocity().getX(), 0.001);
        assertEquals("You have been grappled!", player.nextMessage());
    }

    @Test
    void castingAndFishingDoNothing() {
        player.setVelocity(new Vector());
        reelIn(6, 8, PlayerFishEvent.State.FISHING);
        reelIn(6, 8, PlayerFishEvent.State.CAUGHT_FISH);
        reelIn(0, 0, PlayerFishEvent.State.REEL_IN);
        assertEquals(0, player.getVelocity().length());
        assertNull(player.nextMessage());
    }
}
