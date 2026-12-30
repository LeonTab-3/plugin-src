package com.leontab.turret;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Dispenser;
import org.bukkit.entity.Cow;
import org.bukkit.entity.Zombie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TurretPluginTest {

    private ServerMock server;
    private TurretPlugin plugin;
    private PlayerMock player;
    private Block turret;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(TurretPlugin.class);
        player = server.addPlayer("Player");
        turret = player.getWorld().getBlockAt(5, 5, 5);
        turret.setType(Material.DISPENSER);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theClosestMonsterIsTheTarget() {
        assertNull(plugin.target(turret));
        player.getWorld().spawn(turret.getLocation().clone().add(1, 0, 0), Cow.class);
        player.getWorld().spawn(new Location(player.getWorld(), 15, 5, 5), Zombie.class);
        Zombie near = player.getWorld().spawn(new Location(player.getWorld(), 9, 5, 5), Zombie.class);
        assertEquals(near, plugin.target(turret));
    }

    @Test
    void onlyNamedDispensersShoot() {
        assertFalse(TurretPlugin.isTurret(turret));
        Dispenser state = (Dispenser) turret.getState();
        state.setCustomName("Turret");
        state.update();
        assertTrue(TurretPlugin.isTurret(turret));
    }
}
