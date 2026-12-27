package com.leontab.killstreak;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KillStreakPluginTest {

    private ServerMock server;
    private PlayerMock killer;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(KillStreakPlugin.class);
        killer = server.addPlayer("Killer");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void kill(PlayerMock victim, PlayerMock by) {
        victim.setKiller(by);
        victim.setHealth(0);
        victim.setHealth(20);
    }

    private String streakOf(PlayerMock player) {
        while (player.nextMessage() != null) {
            // Skip older messages
        }
        player.performCommand("killstreak");
        return player.nextMessage().replaceAll("§.", "");
    }

    @Test
    void fifthKillGivesTheReward() {
        for (int i = 1; i <= 4; i++) {
            kill(server.addPlayer("Victim" + i), killer);
        }
        assertFalse(killer.getInventory().contains(Material.GOLDEN_APPLE));
        kill(server.addPlayer("Victim5"), killer);
        assertTrue(killer.getInventory().contains(Material.GOLDEN_APPLE, 2));
        assertEquals("Your streak: 5, your best: 5", streakOf(killer));
    }

    @Test
    void sameVictimCountsOnlyOnce() {
        PlayerMock victim = server.addPlayer("Victim");
        kill(victim, killer);
        kill(victim, killer);
        assertEquals("Your streak: 1, your best: 1", streakOf(killer));
    }

    @Test
    void deathEndsTheStreakButKeepsTheBest() {
        PlayerMock victim = server.addPlayer("Victim");
        kill(victim, killer);
        kill(killer, victim);
        assertEquals("Your streak: 0, your best: 1", streakOf(killer));
    }
}
