package com.leontab.bloodmoon;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BloodMoonPluginTest {

    private ServerMock server;
    private BloodMoonPlugin plugin;
    private PlayerMock admin;
    private World world;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BloodMoonPlugin.class);
        admin = server.addPlayer("Admin");
        admin.setOp(true);
        world = admin.getWorld();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Zombie spawnZombie() {
        Zombie zombie = (Zombie) world.spawnEntity(new Location(world, 0, 10, 0), EntityType.ZOMBIE);
        // Real zombies have this from the start, simulated ones do not
        zombie.registerAttribute(Attribute.GENERIC_ATTACK_DAMAGE);
        server.getPluginManager().callEvent(new CreatureSpawnEvent(zombie, CreatureSpawnEvent.SpawnReason.NATURAL));
        return zombie;
    }

    private List<ItemStack> dropsOf(Zombie zombie) {
        List<ItemStack> drops = new ArrayList<>(List.of(
                new ItemStack(Material.ROTTEN_FLESH, 2), new ItemStack(Material.IRON_SWORD)));
        EntityDeathEvent event = new EntityDeathEvent(zombie, drops, 5);
        server.getPluginManager().callEvent(event);
        assertEquals(drops.size() == 3 ? 10 : 5, event.getDroppedExp());
        return event.getDrops();
    }

    @Test
    void commandStartsItAtNightAndMorningEndsIt() {
        world.setTime(1000);
        admin.performCommand("bloodmoon start");
        assertTrue(plugin.isBloodMoon(world));
        assertTrue(world.getTime() >= 13_000);

        world.setTime(23_500);
        server.getScheduler().performTicks(100);
        assertFalse(plugin.isBloodMoon(world));
    }

    @Test
    void monstersAreStrongerAndDropMore() {
        Zombie normal = spawnZombie();
        admin.performCommand("bloodmoon start");
        Zombie strong = spawnZombie();
        assertEquals(normal.getHealth() * 2, strong.getHealth());
        assertEquals(normal.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE).getValue() * 1.5,
                strong.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE).getValue());

        // The flesh twice, the sword only once
        assertEquals(3, dropsOf(strong).size());
    }

    @Test
    void normalNightChangesNothing() {
        assertEquals(2, dropsOf(spawnZombie()).size());
    }
}
