package com.leontab.sudoku;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class SudokuPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(SudokuPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void thereIsExactlyOneSolution() {
        for (int i = 0; i < 20; i++) {
            int[] fields = Sudoku.create();
            assertEquals(1, Sudoku.countSolutions(fields, 0));
            assertTrue(IntStream.of(fields).filter(number -> number == 0).count() > 15);
        }
    }

    @Test
    void theSolutionWins() {
        player.performCommand("sudoku");
        Sudoku sudoku = (Sudoku) player.getOpenInventory().getTopInventory().getHolder();
        for (int field = 0; field < 36; field++) {
            if (sudoku.fields[field] == 0) {
                for (int number = 1; number <= 6; number++) {
                    sudoku.click(player, field / 6 * 9 + field % 6 + 1, false);
                    if (Sudoku.fits(sudoku.fields, field, number)
                            && Sudoku.countSolutions(sudoku.fields.clone(), 0) == 1) {
                        break;
                    }
                }
            }
        }
        assertTrue(player.nextMessage().startsWith("§aSolved in "));
    }
}
