package com.leontab.minesweeper;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MinesweeperPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Field field;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(MinesweeperPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("minesweeper");
        field = (Field) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void whoOpensAllOtherFieldsWins() {
        field.click(player, 0, false);
        assertFalse(field.mines[0]);
        for (int slot = 0; slot < 54; slot++) {
            if (!field.mines[slot]) {
                field.click(player, slot, false);
            }
        }
        assertTrue(player.nextMessage().startsWith("§aYou found all mines"));
        assertTrue(player.nextMessage().contains("new record"));
    }

    @Test
    void aFlagProtects() {
        field.click(player, 0, false);
        int mine = 1;
        while (!field.mines[mine]) {
            mine++;
        }
        field.click(player, mine, true);
        field.click(player, mine, false);
        assertNull(player.nextMessage());
        field.click(player, mine, true);
        field.click(player, mine, false);
        assertEquals("§cThat was a mine.", player.nextMessage());
        assertEquals(Material.TNT, field.getInventory().getItem(mine).getType());
    }
}
