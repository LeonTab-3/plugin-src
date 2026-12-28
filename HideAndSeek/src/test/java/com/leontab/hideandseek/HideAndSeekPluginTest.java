package com.leontab.hideandseek;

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

class HideAndSeekPluginTest {

    private ServerMock server;
    private HideAndSeekPlugin plugin;
    private final List<PlayerMock> players = new ArrayList<>();

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(HideAndSeekPlugin.class);
        for (String name : List.of("One", "Two", "Three")) {
            players.add(server.addPlayer(name));
        }
        players.get(0).setOp(true);
        players.forEach(player -> player.performCommand("hideandseek"));
        players.get(0).performCommand("hideandseek start");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void seekerHits(Player victim) {
        server.getPluginManager().callEvent(new EntityDamageByEntityEvent(plugin.getSeeker(), victim,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5));
    }

    private void waitSeconds(int seconds) {
        server.getScheduler().performTicks(seconds * 20L);
    }

    private static boolean isRewarded(Player player) {
        return player.getInventory().contains(Material.DIAMOND, 3);
    }

    @Test
    void theSeekerWinsByFindingEverybody() {
        Player seeker = plugin.getSeeker();
        List<Player> hiders = List.copyOf(plugin.getHiders());
        waitSeconds(30);
        seekerHits(hiders.get(0));
        assertTrue(plugin.isRunning());
        seekerHits(hiders.get(1));
        assertFalse(plugin.isRunning());
        assertTrue(isRewarded(seeker));
        assertFalse(isRewarded(hiders.get(0)));
    }

    @Test
    void nobodyIsFoundWhileHiding() {
        seekerHits(plugin.getHiders().get(0));
        assertEquals(2, plugin.getHiders().size());
        PlayerMock seeker = (PlayerMock) plugin.getSeeker();
        assertTrue(seeker.simulatePlayerMove(seeker.getLocation().clone().add(3, 0, 0)).isCancelled());
        waitSeconds(30);
        assertFalse(seeker.simulatePlayerMove(seeker.getLocation().clone().add(3, 0, 0)).isCancelled());
    }

    @Test
    void hidersWinAfterTheTime() {
        Player seeker = plugin.getSeeker();
        List<Player> hiders = List.copyOf(plugin.getHiders());
        waitSeconds(30);
        seekerHits(hiders.get(0));
        waitSeconds(300);
        assertFalse(plugin.isRunning());
        assertTrue(isRewarded(hiders.get(1)));
        assertFalse(isRewarded(hiders.get(0)));
        assertFalse(isRewarded(seeker));
    }

    @Test
    void theGameEndsWhenTheSeekerLeaves() {
        List<Player> hiders = List.copyOf(plugin.getHiders());
        ((PlayerMock) plugin.getSeeker()).disconnect();
        assertFalse(plugin.isRunning());
        assertTrue(isRewarded(hiders.get(0)));
    }
}
