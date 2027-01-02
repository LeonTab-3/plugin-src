package com.leontab.nearcommand;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NearCommandPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        NearCommandPlugin plugin = MockBukkit.load(NearCommandPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "near.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void nearPlayersAreListed() {
        PlayerMock one = server.addPlayer("One");
        PlayerMock two = server.addPlayer("Two");
        one.teleport(player.getLocation().add(50, 0, 0));
        two.teleport(player.getLocation().add(0, 0, -20));
        player.performCommand("near");
        assertEquals("§6Near you:", player.nextMessage());
        assertEquals("§eTwo: §f20 blocks north", player.nextMessage());
        assertEquals("§eOne: §f50 blocks east", player.nextMessage());
        two.setSneaking(true);
        player.performCommand("near 40");
        assertEquals("§6Nobody is near.", player.nextMessage());
    }

    @Test
    void allDirectionsHaveNames() {
        Location here = player.getLocation();
        assertEquals("south", NearCommandPlugin.direction(here, here.clone().add(0, 0, 9)));
        assertEquals("southwest", NearCommandPlugin.direction(here, here.clone().add(-9, 0, 9)));
        assertEquals("west", NearCommandPlugin.direction(here, here.clone().add(-9, 0, 1)));
        assertEquals("northeast", NearCommandPlugin.direction(here, here.clone().add(9, 0, -9)));
        assertEquals("southeast", NearCommandPlugin.direction(here, here.clone().add(9, 0, 9)));
    }
}
