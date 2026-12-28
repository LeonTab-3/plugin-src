package com.leontab.stafftools;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.event.block.BlockBreakEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StaffToolsPluginTest {

    private ServerMock server;
    private StaffToolsPlugin plugin;
    private PlayerMock staff;
    private PlayerMock player;
    private PlayerMock cheater;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(StaffToolsPlugin.class);
        staff = server.addPlayer("Staff");
        staff.setOp(true);
        player = server.addPlayer("Player");
        cheater = server.addPlayer("Cheater");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private static boolean canRead(PlayerMock player, String text) {
        String message;
        while ((message = player.nextMessage()) != null) {
            if (message.contains(text)) {
                return true;
            }
        }
        return false;
    }

    @Test
    void reportsReachTheStaffAndSurviveARestart() {
        player.performCommand("report Cheater flies around");
        assertTrue(canRead(staff, "flies around"));
        assertFalse(canRead(cheater, "flies around"));
        server.getPluginManager().disablePlugin(plugin);
        server.getPluginManager().enablePlugin(plugin);
        assertEquals(List.of("Cheater: flies around (from Player)"), plugin.getReports());
        staff.performCommand("reports close 1");
        assertTrue(plugin.getReports().isEmpty());
    }

    @Test
    void reportsCannotBeSpammed() {
        player.performCommand("report Cheater one");
        player.performCommand("report Cheater two");
        player.performCommand("report Player myself");
        assertEquals(1, plugin.getReports().size());
    }

    @Test
    void onlyStaffReadsTheStaffChat() {
        staff.performCommand("staffchat secret");
        assertTrue(canRead(staff, "secret"));
        assertFalse(canRead(player, "secret"));
        player.performCommand("staffchat hello");
        assertFalse(canRead(staff, "hello"));
    }

    @Test
    void frozenPlayersCannotWalkOrBuild() {
        staff.performCommand("freeze Cheater");
        Location start = cheater.getLocation();
        assertEquals(start, cheater.simulatePlayerMove(start.clone().add(1, 0, 0)).getTo());
        BlockBreakEvent event = new BlockBreakEvent(cheater.getWorld().getBlockAt(0, 50, 0), cheater);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());

        staff.performCommand("freeze Cheater");
        BlockBreakEvent later = new BlockBreakEvent(cheater.getWorld().getBlockAt(0, 50, 0), cheater);
        server.getPluginManager().callEvent(later);
        assertFalse(later.isCancelled());
    }

    @Test
    void staffCannotBeFrozen() {
        PlayerMock second = server.addPlayer("Second");
        second.setOp(true);
        staff.performCommand("freeze Second");
        BlockBreakEvent event = new BlockBreakEvent(second.getWorld().getBlockAt(0, 50, 0), second);
        server.getPluginManager().callEvent(event);
        assertFalse(event.isCancelled());
    }
}
