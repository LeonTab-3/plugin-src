package com.leontab.combatlog;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CombatLogPluginTest {

    private ServerMock server;
    private CombatLogPlugin plugin;
    private PlayerMock attacker;
    private PlayerMock victim;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(CombatLogPlugin.class);
        attacker = server.addPlayer("Attacker");
        victim = server.addPlayer("Victim");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean isBlocked(PlayerMock player, String message) {
        PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(player, message);
        server.getPluginManager().callEvent(event);
        return event.isCancelled();
    }

    @Test
    void hitStartsAFightForBothAndItEndsByItself() {
        victim.simulateDamage(1, attacker);
        assertTrue(plugin.isFighting(attacker));
        assertTrue(plugin.isFighting(victim));

        server.getScheduler().performTicks(14 * 20);
        assertTrue(plugin.isFighting(victim));
        server.getScheduler().performTicks(2 * 20);
        assertFalse(plugin.isFighting(victim));
        assertFalse(plugin.isFighting(attacker));
    }

    @Test
    void loggingOutDuringAFightKills() {
        victim.simulateDamage(1, attacker);
        victim.disconnect();
        assertTrue(victim.isDead());
        assertFalse(plugin.isFighting(attacker));
    }

    @Test
    void loggingOutInPeaceDoesNotKill() {
        victim.disconnect();
        assertFalse(victim.isDead());
    }

    @Test
    void escapeCommandsAreBlockedOnlyDuringAFight() {
        assertFalse(isBlocked(victim, "/home"));
        victim.simulateDamage(1, attacker);
        assertTrue(isBlocked(victim, "/home"));
        assertTrue(isBlocked(victim, "/essentials:HOME bed"));
        assertFalse(isBlocked(victim, "/msg Attacker home"));
    }
}
