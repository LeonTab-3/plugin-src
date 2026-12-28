package com.leontab.infection;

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

class InfectionPluginTest {

    private ServerMock server;
    private InfectionPlugin plugin;
    private final List<PlayerMock> players = new ArrayList<>();

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(InfectionPlugin.class);
        for (String name : List.of("One", "Two", "Three")) {
            players.add(server.addPlayer(name));
        }
        players.get(0).setOp(true);
        players.forEach(player -> player.performCommand("infection"));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void start() {
        players.get(0).performCommand("infection start");
        assertEquals(1, plugin.getZombies().size());
        assertEquals(2, plugin.getHumans().size());
    }

    private boolean hit(Player attacker, Player victim) {
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(attacker, victim,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    private long rewarded() {
        return players.stream().filter(player -> player.getInventory().contains(Material.DIAMOND, 3)).count();
    }

    @Test
    void zombiesWinWhenEveryoneIsInfected() {
        start();
        Player zombie = plugin.getZombies().get(0);
        Player first = plugin.getHumans().get(0);
        Player second = plugin.getHumans().get(1);
        assertFalse(hit(first, zombie)); // Humans cannot infect
        assertEquals(2, plugin.getHumans().size());
        assertFalse(hit(zombie, first));
        assertEquals(1, plugin.getHumans().size());
        hit(first, second); // The new zombie infects too
        assertFalse(plugin.isRunning());
        assertEquals(3, rewarded());
    }

    @Test
    void humansWinAfterTheTime() {
        start();
        server.getScheduler().performTicks(300 * 20);
        assertFalse(plugin.isRunning());
        assertEquals(2, rewarded());
    }

    @Test
    void thereIsAlwaysAZombie() {
        start();
        ((PlayerMock) plugin.getZombies().get(0)).disconnect();
        assertTrue(plugin.isRunning());
        assertEquals(1, plugin.getZombies().size());
        assertEquals(1, plugin.getHumans().size());
        ((PlayerMock) plugin.getZombies().get(0)).disconnect();
        assertFalse(plugin.isRunning());
    }

    @Test
    void normalFightsStayPossible() {
        start();
        PlayerMock spectator = server.addPlayer("Spectator");
        assertTrue(hit(plugin.getZombies().get(0), spectator));
    }

    @Test
    void threePlayersAreNeeded() {
        players.get(2).performCommand("infection"); // Leaves again
        players.get(0).performCommand("infection start");
        assertFalse(plugin.isRunning());
    }
}
