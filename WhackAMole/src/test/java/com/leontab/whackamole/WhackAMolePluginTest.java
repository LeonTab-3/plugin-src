package com.leontab.whackamole;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WhackAMolePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Garden garden;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(WhackAMolePlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("whackamole");
        garden = (Garden) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void hitsCount() {
        for (int i = 0; i < 5; i++) {
            while (garden.mole < 0) {
                server.getScheduler().performOneTick();
            }
            garden.click(player, garden.mole, false);
        }
        garden.click(player, 0, false);
        server.getScheduler().performTicks(600);
        assertEquals("§aTime is up! You hit 4 moles.", player.nextMessage());
    }

    @Test
    void closingEndsTheGame() {
        player.closeInventory();
        server.getScheduler().performTicks(700);
        assertNull(player.nextMessage());
    }
}
