package com.leontab.mobstack;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.World;
import org.bukkit.entity.Zombie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;

import static org.junit.jupiter.api.Assertions.*;

class MobStackPluginTest {

    private ServerMock server;
    private MobStackPlugin plugin;
    private PlayerMock player;
    private World world;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MobStackPlugin.class);
        player = server.addPlayer("Player");
        world = player.getWorld();
        for (int i = 0; i < 3; i++) {
            world.spawn(player.getLocation(), Zombie.class);
        }
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Zombie zombie() {
        List<Zombie> alive = world.getEntitiesByClass(Zombie.class).stream().filter(zombie ->
                !zombie.isDead()).toList();
        assertEquals(1, alive.size());
        return alive.get(0);
    }

    @Test
    void threeBecomeOne() {
        plugin.merge(world);
        assertEquals(3, plugin.count(zombie()));
        assertEquals("§e3x zombie", zombie().getCustomName());
    }

    @Test
    void namesAreRespected() {
        plugin.merge(world);
        Zombie named = world.spawn(player.getLocation(), Zombie.class);
        named.setCustomName("Bob");
        plugin.merge(world);
        assertFalse(named.isDead());
        assertEquals("Bob", named.getCustomName());
    }

    @Test
    void whoCarriesSomethingStaysAlone() {
        Zombie thief = world.getEntitiesByClass(Zombie.class).iterator().next();
        Item item = world.dropItem(player.getLocation(), new ItemStack(Material.DIAMOND_SWORD));
        server.getPluginManager().callEvent(new EntityPickupItemEvent(thief, item, 0));
        plugin.merge(world);
        assertFalse(thief.isDead());
        assertEquals(1, plugin.count(thief));
    }
}
