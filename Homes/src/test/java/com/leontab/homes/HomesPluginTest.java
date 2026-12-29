package com.leontab.homes;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

class HomesPluginTest {

    private ServerMock server;
    private HomesPlugin plugin;
    private PlayerMock player;
    private Location home;
    private Location away;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(HomesPlugin.class);
        player = server.addPlayer("Player");
        home = new Location(player.getWorld(), 10, 60, 10);
        away = new Location(player.getWorld(), 500, 70, 500);
        player.setLocation(home);
        player.performCommand("sethome");
        player.setLocation(away);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void standingStillBringsYouHome() {
        player.performCommand("home");
        server.getScheduler().performTicks(2 * 20);
        assertEquals(away, player.getLocation());
        server.getScheduler().performTicks(20);
        assertEquals(home, player.getLocation());
    }

    @Test
    void movingCancelsTheTeleport() {
        player.performCommand("home");
        player.simulatePlayerMove(away.clone().add(1, 0, 0));
        server.getScheduler().performTicks(5 * 20);
        assertEquals(501, player.getLocation().getX());
    }

    @Test
    void damageCancelsTheTeleport() {
        player.performCommand("home");
        player.simulateDamage(1, server.addPlayer("Attacker"));
        server.getScheduler().performTicks(5 * 20);
        assertEquals(away, player.getLocation());
    }

    @Test
    void numberOfHomesIsLimited() {
        player.performCommand("sethome base");
        player.performCommand("sethome mine");
        player.performCommand("sethome farm");
        player.setLocation(home);
        player.performCommand("home farm"); // The fourth one was refused
        player.performCommand("sethome base"); // Moving an existing home is fine
        player.setLocation(away);
        player.performCommand("home base");
        server.getScheduler().performTicks(3 * 20);
        assertEquals(home, player.getLocation());
    }

    @Test
    void deletedHomeIsGone() {
        player.performCommand("delhome home");
        player.performCommand("home");
        server.getScheduler().performTicks(5 * 20);
        assertEquals(away, player.getLocation());
    }

    @Test
    void homesSurviveARestart() {
        server.getPluginManager().disablePlugin(plugin);
        server.getPluginManager().enablePlugin(plugin);
        player.performCommand("home");
        server.getScheduler().performTicks(3 * 20);
        assertEquals(home, player.getLocation());
    }

    @Test
    void aDamagedFileIsKept() throws IOException {
        plugin.getDataFolder().mkdirs();
        Files.writeString(new File(plugin.getDataFolder(), "homes.yml").toPath(), "a: [broken");
        plugin.onEnable();
        String[] kept = plugin.getDataFolder().list((folder, name) -> name.startsWith("homes.yml.broken-"));
        assertEquals(1, kept.length);
    }
}
