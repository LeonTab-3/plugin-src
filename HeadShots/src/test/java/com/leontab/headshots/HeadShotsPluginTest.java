package com.leontab.headshots;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Snowball;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeadShotsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(HeadShotsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private double hit(double height) {
        PlayerMock victim = server.addPlayer();
        victim.setLocation(player.getLocation());
        Snowball ball = player.getWorld().spawn(player.getLocation().add(0, height, 0), Snowball.class);
        ball.setShooter(player);
        EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(ball, victim,
                EntityDamageEvent.DamageCause.PROJECTILE, 6);
        server.getPluginManager().callEvent(event);
        return event.getDamage();
    }

    @Test
    void theHeadIsWeak() {
        assertEquals(6, hit(1));
        assertNull(player.nextMessage());
        assertEquals(9, hit(1.6));
        assertEquals("§6Headshot!", player.nextMessage());
    }

    @Test
    void fastArrowsAreStillOnTheirWay() {
        BoundingBox body = new BoundingBox(3, 0, -0.3, 3.6, 1.8, 0.3);
        assertEquals(1.65, HeadShotsPlugin.heightOf(new Vector(0, 3, 0), new Vector(3, -1.5, 0), body), 0.01);
        // It flies over the head
        assertEquals(3, HeadShotsPlugin.heightOf(new Vector(0, 3, 0), new Vector(3, 0, 0), body));
    }
}
