package com.leontab.jumppads;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JumpPadsPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Block plate;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(JumpPadsPlugin.class);
        player = server.addPlayer("Player");
        player.setVelocity(new Vector());
        plate = player.getWorld().getBlockAt(0, 50, 0);
        plate.setType(Material.STONE_PRESSURE_PLATE);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void step(Material below) {
        plate.getRelative(BlockFace.DOWN).setType(below);
        server.getPluginManager().callEvent(
                new PlayerInteractEvent(player, Action.PHYSICAL, null, plate, BlockFace.SELF));
    }

    private boolean isHurt(EntityDamageEvent.DamageCause cause) {
        EntityDamageEvent event = new EntityDamageEvent(player, cause, 5);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void padLaunchesInTheDirectionOfThePlayer() {
        Location location = player.getLocation();
        location.setYaw(-90); // East, which is +x
        location.setPitch(80); // Looking down changes nothing
        player.setLocation(location);
        step(Material.SLIME_BLOCK);
        assertEquals(1.5, player.getVelocity().getX(), 0.001);
        assertEquals(1.0, player.getVelocity().getY(), 0.001);
        assertEquals(0, player.getVelocity().getZ(), 0.001);
    }

    @Test
    void normalPlatesDoNothing() {
        step(Material.STONE);
        assertEquals(new Vector(), player.getVelocity());
        assertTrue(isHurt(EntityDamageEvent.DamageCause.FALL));
    }

    @Test
    void onlyTheNextLandingIsSafe() {
        step(Material.SLIME_BLOCK);
        assertTrue(isHurt(EntityDamageEvent.DamageCause.LAVA));
        assertFalse(isHurt(EntityDamageEvent.DamageCause.FALL));
        assertTrue(isHurt(EntityDamageEvent.DamageCause.FALL));
    }
}
