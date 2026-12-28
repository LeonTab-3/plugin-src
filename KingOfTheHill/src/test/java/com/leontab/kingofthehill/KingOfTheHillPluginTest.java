package com.leontab.kingofthehill;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KingOfTheHillPluginTest {

    private ServerMock server;
    private KingOfTheHillPlugin plugin;
    private PlayerMock admin;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(KingOfTheHillPlugin.class);
        admin = server.addPlayer("Admin");
        admin.setOp(true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void startEvent() {
        admin.performCommand("koth sethill");
        admin.performCommand("koth start");
        assertTrue(plugin.isRunning());
    }

    private void seconds(int seconds) {
        server.getScheduler().performTicks(seconds * 20L);
    }

    @Test
    void holdingTheHillAloneWins() {
        startEvent();
        seconds(58);
        assertTrue(plugin.isRunning());
        seconds(3);
        assertFalse(plugin.isRunning());
        assertTrue(admin.getInventory().contains(Material.DIAMOND, 8));
    }

    @Test
    void contestedHillCountsForNobody() {
        startEvent();
        PlayerMock rival = server.addPlayer("Rival");
        rival.setLocation(admin.getLocation());
        seconds(120);
        assertTrue(plugin.isRunning());

        rival.setLocation(admin.getLocation().add(20, 0, 0));
        seconds(61);
        assertFalse(plugin.isRunning());
        assertFalse(rival.getInventory().contains(Material.DIAMOND));
    }

    @Test
    void eventEndsWithoutAWinner() {
        startEvent();
        admin.setLocation(admin.getLocation().add(100, 0, 0));
        seconds(601);
        assertFalse(plugin.isRunning());
        assertFalse(admin.getInventory().contains(Material.DIAMOND));
    }

    @Test
    void playersWithoutPermissionCannotStartIt() {
        admin.performCommand("koth sethill");
        server.addPlayer("Player").performCommand("koth start");
        assertFalse(plugin.isRunning());
    }

    @Test
    void startNeedsAHill() {
        admin.performCommand("koth start");
        assertFalse(plugin.isRunning());
    }
}
