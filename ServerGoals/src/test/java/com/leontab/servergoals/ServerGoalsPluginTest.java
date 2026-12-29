package com.leontab.servergoals;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServerGoalsPluginTest {

    private ServerMock server;
    private ServerGoalsPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ServerGoalsPlugin.class);
        plugin.getConfig().set("goals", List.of("FISH 4", "KILL 2", "NONSENSE", "DANCE 5"));
        plugin.onEnable();
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void fish(int times) {
        for (int i = 0; i < times; i++) {
            plugin.help(alice, Goal.Type.FISH);
        }
    }

    @Test
    void onlyHelpersGetTheReward() {
        fish(3);
        plugin.help(bob, Goal.Type.KILL); // Not the goal right now
        assertFalse(alice.getInventory().contains(Material.DIAMOND));
        fish(1);
        assertTrue(alice.getInventory().contains(Material.DIAMOND, 5));
        assertTrue(bob.getInventory().isEmpty());
    }

    @Test
    void theNextGoalComes() {
        fish(4);
        alice.getInventory().clear();
        fish(4);
        assertTrue(alice.getInventory().isEmpty());
        plugin.help(bob, Goal.Type.KILL);
        plugin.help(bob, Goal.Type.KILL);
        assertTrue(bob.getInventory().contains(Material.DIAMOND));
    }

    @Test
    void theProgressSurvivesARestart() {
        fish(3);
        plugin.onDisable();
        plugin.onEnable();
        fish(1);
        assertTrue(alice.getInventory().contains(Material.DIAMOND, 5));
    }

    @Test
    void wrongLinesAreIgnored() {
        assertNull(Goal.parse("MINE"));
        assertNull(Goal.parse("MINE -4"));
        assertNull(Goal.parse("DANCE 5"));
        assertEquals("Kill 20 monsters", Goal.parse("kill 20").toString());
    }
}
