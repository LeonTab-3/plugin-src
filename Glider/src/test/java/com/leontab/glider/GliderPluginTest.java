package com.leontab.glider;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GliderPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private boolean onGround;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        GliderPlugin plugin = MockBukkit.load(GliderPlugin.class);
        // MockBukkit does not know these two
        player = new PlayerMock(server, "Player") {
            @Override
            public boolean isOnGround() {
                return onGround;
            }

            @Override
            public boolean isInWater() {
                return false;
            }
        };
        server.addPlayer(player);
        player.addAttachment(plugin, "glider.use", true);
        player.getInventory().setItemInOffHand(plugin.createGlider());
        player.setLocation(new Location(player.getWorld(), 0, 100, 0, 0, 0)); // Looks to the south
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void fall(float distance) {
        player.setFallDistance(distance);
        server.getScheduler().performTicks(4);
    }

    @Test
    void fallingPlayersGlideForward() {
        fall(3);
        assertEquals(0.6, player.getVelocity().getZ(), 0.001);
        assertEquals(-0.2, player.getVelocity().getY(), 0.001);
        assertEquals(0, player.getFallDistance());
        assertTrue(player.hasPotionEffect(PotionEffectType.SLOW_FALLING));
    }

    @Test
    void jumpingDoesNotOpenIt() {
        fall(1);
        assertFalse(player.hasPotionEffect(PotionEffectType.SLOW_FALLING));
    }

    @Test
    void itClosesOnTheGroundAndWithoutTheItem() {
        fall(3);
        onGround = true;
        server.getScheduler().performTicks(4);
        onGround = false;
        player.setVelocity(new Vector());
        server.getScheduler().performTicks(4);
        assertEquals(new Vector(), player.getVelocity());
        player.getInventory().setItemInOffHand(null);
        fall(3);
        assertEquals(new Vector(), player.getVelocity());
    }
}
