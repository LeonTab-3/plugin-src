package com.leontab.towerofhanoi;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TowerOfHanoiPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Tower game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(TowerOfHanoiPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("towerofhanoi");
        game = (Tower) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void move(int from, int to) {
        game.click(player, from * 3, false);
        game.click(player, to * 3, false);
    }

    /** The well-known way to solve it. */
    private void solve(int discs, int from, int to) {
        if (discs > 0) {
            int third = 3 - from - to;
            solve(discs - 1, from, third);
            move(from, to);
            solve(discs - 1, third, to);
        }
    }

    @Test
    void theBestWayNeeds31Moves() {
        solve(5, 0, 2);
        assertEquals("§aDone with 31 moves! The best way needs 31.", player.nextMessage());
    }

    @Test
    void aBigDiscNeverLiesOnASmallOne() {
        move(0, 1);
        move(0, 1);
        assertEquals(Material.RED_WOOL, game.getInventory().getItem(40).getType());
        assertNull(game.getInventory().getItem(31));
        assertEquals(Material.ORANGE_WOOL, game.getInventory().getItem(10).getType());
    }
}
