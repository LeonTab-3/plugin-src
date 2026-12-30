package com.leontab.dice;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DicePluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(DicePlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void differentDiceAreRead() {
        assertArrayEquals(new int[]{1, 6}, DicePlugin.read("1"));
        assertArrayEquals(new int[]{2, 20}, DicePlugin.read("2D20"));
        assertArrayEquals(new int[]{1, 100}, DicePlugin.read("d100"));
        assertNull(DicePlugin.read("50"));
        assertNull(DicePlugin.read("2d1"));
        assertNull(DicePlugin.read("six"));
    }

    @Test
    void onlyPlayersNearSeeIt() {
        PlayerMock far = server.addPlayer();
        far.teleport(player.getLocation().add(200, 0, 0));
        player.performCommand("dice 3d6");
        assertTrue(player.nextMessage().startsWith("§bPlayer rolls 3d6: "));
        assertNull(far.nextMessage());
    }
}
