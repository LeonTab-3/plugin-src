package com.leontab.fullmoon;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FullMoonPluginTest {

    private ServerMock server;
    private FullMoonPlugin plugin;
    private PlayerMock player;
    private Zombie zombie;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(FullMoonPlugin.class);
        player = server.addPlayer("Player");
        zombie = player.getWorld().spawn(player.getLocation(), Zombie.class);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private double hit(long time) {
        player.getWorld().setFullTime(time);
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(zombie, player,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 10);
        server.getPluginManager().callEvent(event);
        return event.getDamage();
    }

    @Test
    void undeadAreStrongerAtFullMoon() {
        assertEquals(13, hit(8 * 24_000 + 15_000), 0.001);
        assertEquals(10, hit(8 * 24_000 + 5000), 0.001);
        assertEquals(10, hit(9 * 24_000 + 15_000), 0.001);
    }

    @Test
    void theMoonIsAnnouncedOnce() {
        player.getWorld().setFullTime(15_000);
        plugin.check(player.getWorld());
        plugin.check(player.getWorld());
        assertEquals("§7The full moon rises. Somewhere a wolf howls.", player.nextMessage());
        assertNull(player.nextMessage());
        player.getWorld().setFullTime(24_000 * 3);
        player.performCommand("moon");
        assertEquals("§7Tonight: waning crescent. The next full moon is in 5 nights.", player.nextMessage());
    }
}
