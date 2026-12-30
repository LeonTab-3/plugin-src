package com.leontab.randomspawn;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RandomSpawnPluginTest {

    private ServerMock server;
    private RandomSpawnPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(RandomSpawnPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void newPlayersBeginSomewhere() {
        server.getScheduler().performOneTick();
        PlayerMock guest = server.addPlayer("Guest");
        assertEquals("§aYour adventure begins here!", guest.nextMessage());
        assertEquals(5, guest.getLocation().getY());
        assertNotEquals(player.getLocation(), guest.getLocation());
    }

    @Test
    void itCanBeTurnedOff() {
        plugin.getConfig().set("first-join", false);
        server.getScheduler().performOneTick();
        assertNull(server.addPlayer("Guest").nextMessage());
    }
}
