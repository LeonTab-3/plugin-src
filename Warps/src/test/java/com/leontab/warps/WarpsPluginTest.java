package com.leontab.warps;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WarpsPluginTest {

    private ServerMock server;
    private WarpsPlugin plugin;
    private PlayerMock admin;
    private PlayerMock player;
    private Location shop;
    private Location away;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(WarpsPlugin.class);
        admin = server.addPlayer("Admin");
        admin.setOp(true);
        player = server.addPlayer("Player");
        shop = new Location(admin.getWorld(), 10, 60, 10);
        away = new Location(admin.getWorld(), 500, 70, 500);
        admin.setLocation(shop);
        admin.performCommand("setwarp shop");
        player.setLocation(away);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void waitSeconds(int seconds) {
        server.getScheduler().performTicks(seconds * 20L);
    }

    @Test
    void everyoneCanUseAWarp() {
        player.performCommand("warp SHOP");
        waitSeconds(2);
        assertEquals(away, player.getLocation());
        waitSeconds(1);
        assertEquals(shop, player.getLocation());
    }

    @Test
    void movingCancelsTheTeleport() {
        player.performCommand("warp shop");
        player.simulatePlayerMove(away.clone().add(1, 0, 0));
        waitSeconds(5);
        assertEquals(501, player.getLocation().getX());
    }

    @Test
    void warpsSurviveARestart() {
        server.getPluginManager().disablePlugin(plugin);
        server.getPluginManager().enablePlugin(plugin);
        player.performCommand("warp shop");
        waitSeconds(3);
        assertEquals(shop, player.getLocation());
    }

    @Test
    void onlyOpsChangeWarps() {
        player.performCommand("delwarp shop");
        player.performCommand("setwarp mine");
        player.setLocation(away);
        player.performCommand("warp shop");
        waitSeconds(3);
        assertEquals(shop, player.getLocation());
        assertEquals(List.of("shop"), plugin.onTabComplete(player, plugin.getCommand("warp"), "warp", new String[]{""}));
        admin.performCommand("delwarp shop");
        assertEquals(List.of(), plugin.onTabComplete(player, plugin.getCommand("warp"), "warp", new String[]{"s"}));
    }
}
