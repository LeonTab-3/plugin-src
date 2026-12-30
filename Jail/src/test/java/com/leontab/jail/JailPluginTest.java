package com.leontab.jail;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JailPluginTest {

    private ServerMock server;
    private JailPlugin plugin;
    private PlayerMock player;
    private PlayerMock thief;
    private Location home;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(JailPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "jail.manage", true);
        player.addAttachment(plugin, "jail.exempt", true);
        server.getScheduler().performOneTick();
        thief = server.addPlayer("Thief");
        home = new Location(thief.getWorld(), 100, 5, 100);
        thief.teleport(home);
        player.teleport(new Location(player.getWorld(), 0, 5, 0));
        player.performCommand("jail set");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void prisonersComeBackAfterTheTime() {
        player.performCommand("jail Thief 1m");
        assertEquals(0, thief.getLocation().getBlockX());
        server.getScheduler().performTicks(59 * 20);
        assertTrue(plugin.isJailed(thief));
        server.getScheduler().performTicks(40);
        assertFalse(plugin.isJailed(thief));
        assertEquals(home, thief.getLocation());
    }

    @Test
    void runningAwayDoesNotWork() {
        player.performCommand("jail Thief 1h");
        thief.teleport(home);
        server.getScheduler().performTicks(21);
        assertEquals(0, thief.getLocation().getBlockX());
        PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(thief, "/home");
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
        player.performCommand("unjail Thief");
        assertFalse(plugin.isJailed(thief));
    }

    @Test
    void theTeamCannotBeJailed() {
        player.performCommand("jail Player 1h");
        assertFalse(plugin.isJailed(player));
    }
}
