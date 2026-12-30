package com.leontab.mastermind;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MastermindPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(MastermindPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void colorsAreCountedOnce() {
        assertArrayEquals(new int[]{4, 0}, Code.compare(new int[]{0, 1, 2, 3}, new int[]{0, 1, 2, 3}));
        assertArrayEquals(new int[]{0, 4}, Code.compare(new int[]{0, 1, 2, 3}, new int[]{3, 2, 1, 0}));
        assertArrayEquals(new int[]{1, 0}, Code.compare(new int[]{0, 1, 2, 3}, new int[]{0, 0, 0, 0}));
        assertArrayEquals(new int[]{1, 2}, Code.compare(new int[]{0, 0, 1, 2}, new int[]{0, 1, 0, 5}));
    }

    @Test
    void theRightCodeWins() {
        player.performCommand("mastermind");
        Code code = (Code) player.getOpenInventory().getTopInventory().getHolder();
        code.secret = new int[]{1, 1, 4, 5};
        for (int color : new int[]{0, 0, 0, 0, 1, 1, 4, 5}) {
            code.click(player, 46 + color, false);
        }
        assertEquals("§eTry 1: 0 right, 0 at a wrong place", player.nextMessage());
        player.nextMessage();
        assertEquals("§aYou cracked the code with 2 tries!", player.nextMessage());
    }
}
