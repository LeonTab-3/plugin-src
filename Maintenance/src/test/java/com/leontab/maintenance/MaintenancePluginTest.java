package com.leontab.maintenance;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.PlayerLoginEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;

import static org.junit.jupiter.api.Assertions.*;

class MaintenancePluginTest {

    private ServerMock server;
    private MaintenancePlugin plugin;
    private PlayerMock admin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MaintenancePlugin.class);
        admin = server.addPlayer("Admin");
        admin.addAttachment(plugin, "maintenance.manage", true);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private PlayerLoginEvent login(PlayerMock who) {
        PlayerLoginEvent event = new PlayerLoginEvent(who, "localhost", InetAddress.getLoopbackAddress());
        server.getPluginManager().callEvent(event);
        return event;
    }

    @Test
    void closingKicksEverybodyElse() {
        admin.performCommand("maintenance on &cBack at 8");
        assertTrue(admin.isOnline());
        assertFalse(player.isOnline());
        assertEquals("§cBack at 8", login(player).getKickMessage());
        assertTrue(plugin.getConfig().getBoolean("closed"));
    }

    @Test
    void theTeamCanJoin() {
        admin.performCommand("maintenance on");
        assertEquals(PlayerLoginEvent.Result.KICK_OTHER, login(player).getResult());
        player.addAttachment(plugin, "maintenance.join", true);
        assertEquals(PlayerLoginEvent.Result.ALLOWED, login(player).getResult());
    }

    @Test
    void everybodyCanJoinAfterOpening() {
        admin.performCommand("maintenance on");
        admin.performCommand("maintenance off");
        assertEquals(PlayerLoginEvent.Result.ALLOWED, login(player).getResult());
    }
}
