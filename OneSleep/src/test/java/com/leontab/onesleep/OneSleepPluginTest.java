package com.leontab.onesleep;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.World;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OneSleepPluginTest {

    private static final long NIGHT = 3 * 24000 + 14000;

    private ServerMock server;
    private World world;
    private PlayerMock alice;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(OneSleepPlugin.class);
        alice = server.addPlayer("Alice");
        server.addPlayer("Bob");
        server.addPlayer("Carol");
        world = alice.getWorld();
        world.setFullTime(NIGHT);
        world.setStorm(true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void goToBed(PlayerBedEnterEvent.BedEnterResult result) {
        server.getPluginManager().callEvent(new PlayerBedEnterEvent(alice, world.getBlockAt(0, 60, 0), result));
        alice.setSleeping(result == PlayerBedEnterEvent.BedEnterResult.OK);
    }

    private boolean isMorning() {
        // The clock of the world may go on by itself
        return world.getFullTime() >= 4 * 24000 && world.getFullTime() < 4 * 24000 + 1000;
    }

    @Test
    void oneSleeperIsEnough() {
        goToBed(PlayerBedEnterEvent.BedEnterResult.OK);
        server.getScheduler().performTicks(50);
        assertFalse(isMorning());
        server.getScheduler().performTicks(60);
        assertTrue(isMorning());
        assertFalse(world.hasStorm());
    }

    @Test
    void gettingUpEarlySkipsNothing() {
        goToBed(PlayerBedEnterEvent.BedEnterResult.OK);
        server.getScheduler().performTicks(50);
        alice.setSleeping(false);
        server.getScheduler().performTicks(60);
        assertFalse(isMorning());
    }

    @Test
    void failedSleepSkipsNothing() {
        goToBed(PlayerBedEnterEvent.BedEnterResult.NOT_SAFE);
        server.getScheduler().performTicks(110);
        assertFalse(isMorning());
    }
}
