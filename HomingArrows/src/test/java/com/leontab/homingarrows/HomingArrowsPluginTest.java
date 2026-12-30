package com.leontab.homingarrows;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.entity.Cow;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.Zombie;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HomingArrowsPluginTest {

    private ServerMock server;
    private HomingArrowsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(HomingArrowsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "homingarrows.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theSpeedStaysTheSame() {
        Vector turned = HomingArrowsPlugin.turned(new Vector(0, 0, 3), new Vector(5, 0, 0), 0.3);
        assertEquals(3, turned.length(), 0.001);
        assertTrue(turned.getX() > 0 && turned.getZ() > turned.getX());
    }

    @Test
    void onlyMonstersInFrontAreTargets() {
        Snowball arrow = player.getWorld().spawn(new Location(player.getWorld(), 0, 6, 0), Snowball.class);
        arrow.setVelocity(new Vector(0, 0, 1));
        player.getWorld().spawn(new Location(player.getWorld(), 0, 5, 3), Cow.class);
        player.getWorld().spawn(new Location(player.getWorld(), 0, 5, -4), Zombie.class);
        assertNull(plugin.target(arrow));
        Zombie front = player.getWorld().spawn(new Location(player.getWorld(), 1, 5, 7), Zombie.class);
        assertEquals(front, plugin.target(arrow));
    }
}
