package com.leontab.blackhole;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.entity.Zombie;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlackHolePluginTest {

    private ServerMock server;
    private BlackHolePlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BlackHolePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "blackhole.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void closeThingsArePulledHarder() {
        Vector middle = new Vector(0, 0, 0);
        double far = BlackHolePlugin.force(new Vector(8, 0, 0), middle, 9).length();
        double near = BlackHolePlugin.force(new Vector(4, 0, 0), middle, 9).length();
        assertTrue(near > far);
        assertTrue(BlackHolePlugin.force(new Vector(4, 0, 0), middle, 9).getX() < 0);
        assertEquals(0, BlackHolePlugin.force(new Vector(0.1, 0, 0), middle, 9).length());
    }

    @Test
    void theCollapseHurts() {
        Zombie near = player.getWorld().spawn(new Location(player.getWorld(), 30, 5, 30), Zombie.class);
        Zombie far = player.getWorld().spawn(new Location(player.getWorld(), 37, 5, 30), Zombie.class);
        plugin.open(near.getLocation(), player);
        assertNotEquals(0, far.getVelocity().length());
        assertEquals(20, near.getHealth());
        server.getScheduler().performTicks(90);
        assertEquals(14, near.getHealth());
        assertEquals(20, far.getHealth());
    }
}
