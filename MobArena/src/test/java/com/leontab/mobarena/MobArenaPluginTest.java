package com.leontab.mobarena;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.LivingEntityMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import be.seeseemelk.mockbukkit.entity.SkeletonMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MobArenaPluginTest {

    private ServerMock server;
    private MobArenaPlugin plugin;
    private PlayerMock player;
    private Location home;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MobArenaPlugin.class);
        player = server.addPlayer("Player");
        player.setOp(true);
        player.setLocation(new Location(player.getWorld(), 0, 5, 0));
        player.performCommand("mobarena set");
        home = new Location(player.getWorld(), 500, 5, 500);
        player.setLocation(home);
        player.performCommand("mobarena");
        player.performCommand("mobarena start");
        assertTrue(plugin.isPlaying(player));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void waitSeconds(int seconds) {
        server.getScheduler().performTicks(seconds * 20L);
    }

    private void killMonsters() {
        for (Entity monster : List.copyOf(plugin.getMonsters())) {
            ((LivingEntityMock) monster).setHealth(0);
        }
        waitSeconds(1);
    }

    @Test
    void wavesGetBiggerAndGiveRewards() {
        waitSeconds(5);
        assertEquals(3, plugin.getMonsters().size());
        killMonsters();
        assertTrue(player.getInventory().contains(Material.EMERALD, 1));
        waitSeconds(5);
        assertEquals(4, plugin.getMonsters().size());
    }

    @Test
    void ridersBelongToTheWave() {
        server.getPluginManager().registerEvents(new Listener() {
            @EventHandler
            public void onSpawn(EntitySpawnEvent event) {
                SkeletonMock rider = new SkeletonMock(server, UUID.randomUUID());
                server.registerEntity(rider);
                event.getEntity().addPassenger(rider);
            }
        }, plugin);
        waitSeconds(5);
        assertEquals(6, plugin.getMonsters().size());
        killMonsters();
        assertTrue(player.getInventory().contains(Material.EMERALD, 1));
    }

    @Test
    void theLastWaveEndsTheFight() {
        for (int i = 0; i < 10; i++) {
            assertTrue(plugin.isRunning());
            waitSeconds(5);
            killMonsters();
        }
        assertFalse(plugin.isRunning());
        assertTrue(player.getInventory().contains(Material.EMERALD, 10));
        assertTrue(player.getInventory().contains(Material.DIAMOND, 5));
        assertEquals(home, player.getLocation());
    }

    @Test
    void dyingEndsTheFightAndRemovesTheMonsters() {
        waitSeconds(5);
        List<Entity> monsters = List.copyOf(plugin.getMonsters());
        player.setHealth(0);
        assertFalse(plugin.isRunning());
        assertTrue(monsters.stream().noneMatch(Entity::isValid));
    }

    @Test
    void leavingTheArenaIsLosing() {
        Location away = new Location(player.getWorld(), 100, 5, 0);
        player.setLocation(away);
        waitSeconds(1);
        assertFalse(plugin.isRunning());
        assertEquals(away, player.getLocation());
        assertFalse(player.getInventory().contains(Material.EMERALD));
    }

    @Test
    void monstersLeaveItemsOnTheGround() {
        waitSeconds(5);
        Item sword = player.getWorld().dropItem(player.getLocation(), new ItemStack(Material.DIAMOND_SWORD));
        EntityPickupItemEvent event = new EntityPickupItemEvent((LivingEntity) plugin.getMonsters().get(0), sword, 0);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
    }
}
