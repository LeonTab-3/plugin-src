package com.leontab.lasertag;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.RayTraceResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class LaserTagPluginTest {

    private ServerMock server;
    private LaserTagPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;
    private long now = 1_000_000;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LaserTagPlugin.class);
        plugin.clock = new Clock() {
            @Override
            public ZoneId getZone() {
                return ZoneOffset.UTC;
            }

            @Override
            public Clock withZone(ZoneId zone) {
                return this;
            }

            @Override
            public Instant instant() {
                return Instant.ofEpochMilli(now);
            }
        };
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        alice.addAttachment(plugin, "lasertag.manage", true);
        plugin.aim = shooter -> hit(shooter.equals(alice) ? bob : alice);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private static RayTraceResult hit(Player victim) {
        return new RayTraceResult(victim.getEyeLocation().toVector(), victim);
    }

    private void start() {
        alice.performCommand("lasertag");
        bob.performCommand("lasertag");
        alice.performCommand("lasertag start");
        assertTrue(plugin.isRunning());
    }

    private ItemStack gunOf(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (plugin.isGun(item)) {
                return item;
            }
        }
        return null;
    }

    private void shoot(Player player) {
        server.getPluginManager().callEvent(
                new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR, gunOf(player), null, BlockFace.SELF));
        now += 1000;
    }

    private void waitSeconds(int seconds) {
        server.getScheduler().performTicks(seconds * 20L);
    }

    @Test
    void mostHitsWin() {
        start();
        shoot(alice);
        shoot(bob); // Was just hit
        now += 3000;
        shoot(alice);
        waitSeconds(180);
        assertFalse(plugin.isRunning());
        assertTrue(alice.getInventory().contains(Material.DIAMOND, 3));
        assertFalse(bob.getInventory().contains(Material.DIAMOND));
        assertNull(gunOf(alice));
        assertNull(gunOf(bob));
    }

    @Test
    void theLaserHasToLoad() {
        start();
        int[] shots = {0};
        plugin.aim = shooter -> {
            shots[0]++;
            return null;
        };
        shoot(alice);
        now -= 900;
        shoot(alice);
        assertEquals(1, shots[0]);
        shoot(alice);
        assertEquals(2, shots[0]);
    }

    @Test
    void theLaserCannotBeKept() {
        start();
        ItemStack gun = gunOf(alice);
        assertNotNull(gun);
        alice.setHealth(0);
        assertTrue(alice.getWorld().getEntitiesByClass(Item.class).stream()
                .noneMatch(item -> plugin.isGun(item.getItemStack())));
        alice.performCommand("lasertag stop");
        assertNull(gunOf(bob));
        alice.getInventory().addItem(gun);
        server.getPluginManager().callEvent(new PlayerJoinEvent(alice, ""));
        assertNull(gunOf(alice));
    }

    @Test
    void theLastPlayerWinsWithTheirPoints() {
        start();
        shoot(alice);
        bob.disconnect();
        assertFalse(plugin.isRunning());
        assertTrue(alice.getInventory().contains(Material.DIAMOND, 3));
    }

    @Test
    void needsTwoPlayersWithRoom() {
        alice.performCommand("lasertag");
        alice.performCommand("lasertag start");
        assertFalse(plugin.isRunning());
        // MockBukkit also counts the slots of the armor and the other hand
        for (int slot = 0; slot < bob.getInventory().getSize(); slot++) {
            bob.getInventory().setItem(slot, new ItemStack(Material.DIRT, 64));
        }
        bob.performCommand("lasertag");
        alice.performCommand("lasertag start");
        assertFalse(plugin.isRunning());
    }
}
