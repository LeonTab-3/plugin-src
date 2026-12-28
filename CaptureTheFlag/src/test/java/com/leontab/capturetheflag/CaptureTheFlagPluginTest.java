package com.leontab.capturetheflag;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CaptureTheFlagPluginTest {

    private ServerMock server;
    private CaptureTheFlagPlugin plugin;
    private Location redFlag;
    private Location blueFlag;
    private Location start;
    private final List<PlayerMock> players = new ArrayList<>();

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(CaptureTheFlagPlugin.class);
        server.getScheduler().performOneTick();
        for (String name : List.of("One", "Two", "Three", "Four")) {
            players.add(server.addPlayer(name));
        }
        PlayerMock admin = players.get(0);
        admin.addAttachment(plugin, "ctf.manage", true);
        // The world of MockBukkit has grass at y 4
        redFlag = new Location(admin.getWorld(), 10, 5, 0);
        blueFlag = new Location(admin.getWorld(), 40, 5, 0);
        start = new Location(admin.getWorld(), 100, 5, 100);
        admin.teleport(redFlag);
        admin.performCommand("ctf setflag red");
        admin.teleport(blueFlag);
        admin.performCommand("ctf setflag blue");
        players.forEach(player -> {
            player.teleport(start);
            player.performCommand("ctf");
        });
        admin.performCommand("ctf start");
        assertTrue(plugin.isRunning());
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void walk(Player player, Location flag) {
        server.getPluginManager().callEvent(new PlayerMoveEvent(player, player.getLocation(),
                flag.clone().add(0.5, 0, 0.5)));
    }

    @Test
    void teamsAreEquallyBig() {
        assertEquals(2, plugin.getRed().players.size());
        assertEquals(2, plugin.getBlue().players.size());
        assertEquals(10, plugin.getRed().players.get(0).getLocation().getBlockX());
    }

    @Test
    void threeCapturesWin() {
        List<Player> winners = List.copyOf(plugin.getRed().players);
        Player runner = winners.get(0);
        for (int i = 0; i < 3; i++) {
            walk(runner, blueFlag);
            assertEquals(Material.AIR, blueFlag.getBlock().getType());
            assertTrue(runner.isGlowing());
            walk(runner, redFlag);
            assertEquals(Material.BLUE_BANNER, blueFlag.getBlock().getType());
            assertFalse(runner.isGlowing());
        }
        assertFalse(plugin.isRunning());
        for (Player winner : winners) {
            assertTrue(winner.getInventory().contains(Material.DIAMOND, 3));
            assertEquals(start, winner.getLocation());
        }
    }

    @Test
    void theOwnFlagHasToBeAtHome() {
        Player runner = plugin.getRed().players.get(0);
        Player thief = plugin.getBlue().players.get(0);
        walk(runner, blueFlag);
        walk(thief, redFlag);
        walk(runner, redFlag);
        assertEquals(0, plugin.getRed().captures);
        ((PlayerMock) thief).setHealth(0);
        assertEquals(Material.RED_BANNER, redFlag.getBlock().getType());
        walk(runner, redFlag);
        assertEquals(1, plugin.getRed().captures);
    }

    @Test
    void teammatesCannotHurtEachOther() {
        List<Player> team = plugin.getRed().players;
        assertTrue(hit(team.get(0), team.get(1)).isCancelled());
        assertFalse(hit(team.get(0), plugin.getBlue().players.get(0)).isCancelled());
    }

    private EntityDamageByEntityEvent hit(Player attacker, Player victim) {
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(attacker, victim,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5);
        server.getPluginManager().callEvent(event);
        return event;
    }

    @Test
    void anEmptyTeamLoses() {
        List<Player> team = List.copyOf(plugin.getBlue().players);
        ((PlayerMock) team.get(0)).disconnect();
        assertTrue(plugin.isRunning());
        ((PlayerMock) team.get(1)).disconnect();
        assertFalse(plugin.isRunning());
    }
}
