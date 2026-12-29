package com.leontab.slimefinder;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SlimeFinderPluginTest {

    @Test
    void theMapShowsNorthOnTop() {
        // The only slime chunk is north-east of the player, and the chunk south of the player is not loaded
        List<String> map = SlimeFinderPlugin.drawMap(10, -5, 1,
                (x, z) -> x == 10 && z == -4 ? null : x == 11 && z == -6);
        assertEquals(5, map.size());
        assertEquals("§7█§7█§a█", map.get(1));
        assertEquals("§7█§7◆§7█", map.get(2));
        assertEquals("§7█§8█§7█", map.get(3));
        assertTrue(map.get(4).contains("not in a slime chunk"));
    }

    @Test
    void tellsWhenYouAreInASlimeChunk() {
        List<String> map = SlimeFinderPlugin.drawMap(0, 0, 2, (x, z) -> x == 0 && z == 0);
        assertEquals("§7█§7█§a◆§7█§7█", map.get(3));
        assertTrue(map.get(6).contains("You are in a slime chunk"));
    }

    @Test
    void thereAreNoArguments() {
        ServerMock server = MockBukkit.mock();
        try {
            SlimeFinderPlugin plugin = MockBukkit.load(SlimeFinderPlugin.class);
            PlayerMock player = server.addPlayer("Player");
            player.addAttachment(plugin, "slimefinder.use", true);
            player.performCommand("slimechunk 5");
            assertEquals("/slimechunk", player.nextMessage());
        } finally {
            MockBukkit.unmock();
        }
    }
}
