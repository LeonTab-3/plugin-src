package com.leontab.binarypuzzle;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class BinaryPuzzlePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Grid game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(BinaryPuzzlePlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("binarypuzzle");
        game = (Grid) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void threeInARowAreWrong() {
        Arrays.fill(game.fields, 0);
        game.fields[0] = 1;
        game.fields[1] = 1;
        assertTrue(game.isAllowed(0));
        game.fields[2] = 1;
        assertFalse(game.isAllowed(0));
        game.fields[2] = 2;
        game.fields[3] = 1;
        game.fields[5] = 1;
        assertFalse(game.isAllowed(0));
    }

    @Test
    void clicksCanSolveIt() {
        // Tries both colors in every free field until all lines are right
        assertTrue(solve(0));
        assertEquals("§aSolved! Every line is right.", player.nextMessage());
    }

    private boolean solve(int field) {
        if (field == game.fields.length) {
            return true;
        }
        if (game.given[field]) {
            return solve(field + 1);
        }
        for (int i = 0; i < 2; i++) {
            game.click(player, Grid.slot(field), false);
            if (game.isAllowed(field) && solve(field + 1)) {
                return true;
            }
        }
        game.click(player, Grid.slot(field), false);
        return false;
    }
}
