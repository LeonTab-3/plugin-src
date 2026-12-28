package com.leontab.manhunt;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import be.seeseemelk.mockbukkit.entity.ZombieMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.block.Action;
import org.bukkit.block.BlockFace;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CompassMeta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ManHuntPluginTest {

    private ServerMock server;
    private ManHuntPlugin plugin;
    private PlayerMock runner;
    private PlayerMock hunter;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ManHuntPlugin.class);
        runner = server.addPlayer("Runner");
        hunter = server.addPlayer("Hunter");
        runner.setOp(true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private long compasses(PlayerMock player) {
        return Arrays.stream(player.getInventory().getContents()).filter(plugin::isCompass).count();
    }

    private ItemStack useCompass() {
        ItemStack compass = Arrays.stream(hunter.getInventory().getContents()).filter(plugin::isCompass)
                .findFirst().orElseThrow();
        server.getPluginManager().callEvent(
                new PlayerInteractEvent(hunter, Action.RIGHT_CLICK_AIR, compass, null, BlockFace.SELF));
        return compass;
    }

    @Test
    void onlyHuntersGetACompass() {
        runner.performCommand("manhunt start Runner");
        assertEquals(1, compasses(hunter));
        assertEquals(0, compasses(runner));
        PlayerMock late = server.addPlayer("Late");
        assertEquals(1, compasses(late));
    }

    @Test
    void compassPointsToTheRunner() {
        runner.performCommand("manhunt start Runner");
        Location hideout = new Location(runner.getWorld(), 300, 70, -200);
        runner.setLocation(hideout);
        CompassMeta meta = (CompassMeta) useCompass().getItemMeta();
        assertEquals(hideout, meta.getLodestone());
        assertFalse(meta.isLodestoneTracked());
    }

    @Test
    void huntersWinWhenTheRunnerDies() {
        runner.performCommand("manhunt start Runner");
        hunter.setHealth(0);
        assertTrue(plugin.isRunning());
        runner.setHealth(0);
        assertFalse(plugin.isRunning());
        assertEquals(0, compasses(hunter));
    }

    @Test
    void runnerWinsWhenTheDragonDies() {
        runner.performCommand("manhunt start Runner");
        ZombieMock dragon = new ZombieMock(server, UUID.randomUUID()) {
            @Override
            public EntityType getType() {
                return EntityType.ENDER_DRAGON;
            }
        };
        server.getPluginManager().callEvent(new EntityDeathEvent(dragon, new ArrayList<>(), 0));
        assertFalse(plugin.isRunning());
    }

    @Test
    void normalCompassesAreNotTouched() {
        hunter.getInventory().addItem(new ItemStack(Material.COMPASS));
        runner.performCommand("manhunt start Runner");
        runner.performCommand("manhunt stop");
        assertEquals(0, compasses(hunter));
        assertTrue(hunter.getInventory().contains(Material.COMPASS));
    }

    @Test
    void onlyOpsStartAHunt() {
        hunter.performCommand("manhunt start Runner");
        assertFalse(plugin.isRunning());
    }
}
