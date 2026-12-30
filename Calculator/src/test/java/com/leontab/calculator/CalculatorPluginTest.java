package com.leontab.calculator;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CalculatorPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(CalculatorPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theRulesAreRight() {
        assertEquals(27, CalculatorPlugin.calculate("3 * (4 + 5)"));
        assertEquals(14, CalculatorPlugin.calculate("2+3*4"));
        assertEquals(-3, CalculatorPlugin.calculate("2 - 5"));
        assertEquals(512, CalculatorPlugin.calculate("2^3^2"));
        assertEquals(2.5, CalculatorPlugin.calculate("5/2"));
        assertEquals(332, CalculatorPlugin.calculate("5 stacks + 12"));
        assertEquals(3456, CalculatorPlugin.calculate("2 chests"));
        assertEquals(6, CalculatorPlugin.calculate("2 x 3"));
        for (String wrong : List.of("2+", "(2", "hello", "1..2", "2 2 )")) {
            assertTrue(Double.isNaN(CalculatorPlugin.calculate(wrong)), wrong);
        }
    }

    @Test
    void stacksAreShown() {
        player.performCommand("calc 1728 + 64 * 2 + 5");
        assertEquals("§a= 1861§7 (1 chest + 2 stacks + 5)", player.nextMessage());
        player.performCommand("calc 1 / 3");
        assertEquals("§a= 0.3333", player.nextMessage());
        player.performCommand("calc 1 / 0");
        assertEquals("§cI do not understand this.", player.nextMessage());
    }
}
