package com.leontab.battleship;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BattleshipPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;
    private Battle battle;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(BattleshipPlugin.class);
        player = server.addPlayer("Player");
        other = server.addPlayer("Other");
        battle = new Battle(player, other);
        battle.begin();
        player.nextMessage();
        other.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void everybodyHasNineShipFields() {
        for (int i = 0; i < 200; i++) {
            int count = 0;
            for (boolean field : Battle.hide()) {
                count += field ? 1 : 0;
            }
            assertEquals(9, count);
        }
    }

    @Test
    void whoHitsShootsAgain() {
        for (int field = 0; field < Battle.FIELDS; field++) {
            if (battle.ships[1][field]) {
                battle.shoot(0, field);
            }
        }
        assertEquals("§aPlayer sank all ships and wins!", player.nextMessage());
        assertEquals("§aPlayer sank all ships and wins!", other.nextMessage());
    }

    @Test
    void waterEndsTheTurn() {
        int water = 0;
        while (battle.ships[1][water]) {
            water++;
        }
        battle.shoot(1, 0);
        assertNull(player.nextMessage());
        battle.shoot(0, water);
        assertEquals("§eIt is your turn.", other.nextMessage());
        other.closeInventory();
        assertEquals("§cOther left the battle.", player.nextMessage());
    }
}
