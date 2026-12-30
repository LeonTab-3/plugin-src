package com.leontab.blackjack;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BlackjackPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(BlackjackPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void acesAreFlexible() {
        assertEquals(21, Table.count(List.of(0, 12)));
        assertEquals(12, Table.count(List.of(0, 13)));
        assertEquals(21, Table.count(List.of(0, 9, 22)));
        assertEquals(25, Table.count(List.of(9, 22, 4)));
    }

    @Test
    void tooMuchAlwaysLoses() {
        assertEquals(-1, Table.compare(22, 25));
        assertEquals(1, Table.compare(12, 22));
        assertEquals(0, Table.compare(18, 18));
        assertEquals(1, Table.compare(20, 19));
    }

    @Test
    void aRoundEnds() {
        player.performCommand("blackjack");
        Table table = (Table) player.getOpenInventory().getTopInventory().getHolder();
        table.click(player, 32, false);
        assertTrue(player.nextMessage().contains(" to "));
        assertEquals(Material.EMERALD, table.getInventory().getItem(30).getType());
    }
}
