package com.leontab.hotpotato;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HotPotatoPluginTest {

    private ServerMock server;
    private HotPotatoPlugin plugin;
    private final List<PlayerMock> players = new ArrayList<>();

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(HotPotatoPlugin.class);
        for (String name : List.of("One", "Two", "Three")) {
            players.add(server.addPlayer(name));
        }
        players.get(0).setOp(true);
        players.forEach(player -> player.performCommand("hotpotato"));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void start() {
        players.get(0).performCommand("hotpotato start");
        assertNotNull(plugin.getHolder());
    }

    private PlayerMock someoneElse() {
        return players.stream().filter(player -> !player.equals(plugin.getHolder())).findFirst().orElseThrow();
    }

    private boolean hit(Player attacker, Player victim) {
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(attacker, victim,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void hitPassesOnThePotato() {
        start();
        Player holder = plugin.getHolder();
        PlayerMock other = someoneElse();
        assertFalse(hit(other, holder));
        assertEquals(holder, plugin.getHolder());
        assertFalse(hit(holder, other));
        assertEquals(other, plugin.getHolder());
    }

    @Test
    void lastPlayerWins() {
        start();
        Player firstOut = plugin.getHolder();
        server.getScheduler().performTicks(30 * 20);
        assertNotNull(plugin.getHolder());
        assertNotEquals(firstOut, plugin.getHolder());
        Player secondOut = plugin.getHolder();
        server.getScheduler().performTicks(30 * 20);
        assertNull(plugin.getHolder());
        for (PlayerMock player : players) {
            boolean won = !player.equals(firstOut) && !player.equals(secondOut);
            assertEquals(won, player.getInventory().contains(Material.DIAMOND, 5));
        }
    }

    @Test
    void leavingPlayersAreOut() {
        start();
        ((PlayerMock) plugin.getHolder()).disconnect();
        assertNotNull(plugin.getHolder());
        ((PlayerMock) plugin.getHolder()).disconnect();
        assertNull(plugin.getHolder());
    }

    @Test
    void normalFightsStayPossible() {
        start();
        PlayerMock spectator = server.addPlayer("Spectator");
        assertTrue(hit(plugin.getHolder(), spectator));
        players.get(0).performCommand("hotpotato stop");
        assertTrue(hit(players.get(0), players.get(1)));
    }

    @Test
    void onlyOpsStart() {
        players.get(1).performCommand("hotpotato start");
        assertNull(plugin.getHolder());
    }
}
