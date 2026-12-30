package com.leontab.pregenerator;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PregeneratorPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        PregeneratorPlugin plugin = MockBukkit.load(PregeneratorPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "pregenerator.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theSpiralReachesEveryChunkOnce() {
        Set<String> seen = new HashSet<>();
        for (int step = 0; step < 49; step++) {
            int[] place = PregeneratorPlugin.spiral(step);
            assertTrue(Math.abs(place[0]) <= 3 && Math.abs(place[1]) <= 3);
            seen.add(place[0] + " " + place[1]);
        }
        assertEquals(49, seen.size());
        assertArrayEquals(new int[]{0, 0}, PregeneratorPlugin.spiral(0));
        assertEquals(4, Math.max(Math.abs(PregeneratorPlugin.spiral(49)[0]),
                Math.abs(PregeneratorPlugin.spiral(49)[1])));
    }

    @Test
    void numbersAreChecked() {
        player.performCommand("pregen 10001");
        assertEquals("§cUse a number of blocks up to 10000.", player.nextMessage());
        player.performCommand("pregen stop");
        assertEquals("§eNothing is running.", player.nextMessage());
    }
}
