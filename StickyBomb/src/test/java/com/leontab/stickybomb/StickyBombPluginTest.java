package com.leontab.stickybomb;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StickyBombPluginTest {

    private ServerMock server;
    private StickyBombPlugin plugin;
    private PlayerMock player;
    private PlayerMock victim;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(StickyBombPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "stickybomb.give", true);
        victim = server.addPlayer("Victim");
        victim.setLocation(player.getLocation().add(20, 0, 0));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void itSticksToPlayers() {
        plugin.stick(victim.getLocation(), player);
        assertEquals("§cA bomb sticks to you!", victim.nextMessage());
        plugin.stick(player.getLocation().add(8, 0, 0), player);
        assertNull(victim.nextMessage());
    }

    @Test
    void itMovesWithTheVictim() {
        Location place = victim.getLocation();
        victim.setLocation(place.clone().add(5, 0, 0));
        assertEquals(victim.getLocation(), StickyBombPlugin.where(place, victim));
        assertEquals(place, StickyBombPlugin.where(place, null));
    }
}
