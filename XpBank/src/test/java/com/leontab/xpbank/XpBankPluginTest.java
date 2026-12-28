package com.leontab.xpbank;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class XpBankPluginTest {

    private XpBankPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        plugin = MockBukkit.load(XpBankPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void pointsMatchTheGame() {
        // Numbers from the Minecraft wiki
        assertEquals(7, Experience.pointsAt(1));
        assertEquals(352, Experience.pointsAt(16));
        assertEquals(394, Experience.pointsAt(17));
        assertEquals(1395, Experience.pointsAt(30));
        assertEquals(1507, Experience.pointsAt(31));
        assertEquals(1628, Experience.pointsAt(32));
    }

    @Test
    void nothingIsLostOnTheWay() {
        player.setLevel(30);
        player.performCommand("xpbank deposit all");
        assertEquals(0, player.getLevel());
        assertEquals(1395, plugin.bankOf(player));
        player.performCommand("xpbank withdraw all");
        assertEquals(30, player.getLevel());
        assertEquals(0, plugin.bankOf(player));
    }

    @Test
    void levelsCanBeMovedPartly() {
        player.setLevel(30);
        player.performCommand("xpbank deposit 13");
        assertEquals(17, player.getLevel());
        assertEquals(1395 - 394, plugin.bankOf(player));
        player.performCommand("xpbank withdraw 5");
        assertEquals(22, player.getLevel());
        assertEquals(1395, plugin.bankOf(player) + Experience.pointsOf(player));
    }

    @Test
    void wrongNumbersChangeNothing() {
        player.setLevel(30);
        for (String number : new String[]{"0", "-5", "many", "99999"}) {
            player.performCommand("xpbank deposit " + number);
        }
        assertEquals(30, player.getLevel());
        assertEquals(0, plugin.bankOf(player));
    }
}
