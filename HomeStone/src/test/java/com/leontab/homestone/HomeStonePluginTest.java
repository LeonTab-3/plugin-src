package com.leontab.homestone;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HomeStonePluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        HomeStonePlugin plugin = MockBukkit.load(HomeStonePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "homestone.give", true);
        player.performCommand("homestone");
        player.setLocation(new Location(player.getWorld(), 500, 5, 500));
        player.setBedSpawnLocation(new Location(player.getWorld(), 20, 5, 20), true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItem(0), null, BlockFace.SELF, EquipmentSlot.HAND));
    }

    @Test
    void whoWaitsComesHome() {
        click();
        server.getScheduler().performTicks(90);
        assertEquals(500, player.getLocation().getBlockX());
        server.getScheduler().performTicks(20);
        assertEquals(20, player.getLocation().getBlockX());
    }

    @Test
    void whoMovesStays() {
        click();
        server.getPluginManager().callEvent(new PlayerMoveEvent(player, player.getLocation(),
                player.getLocation().add(1, 0, 0)));
        server.getScheduler().performTicks(200);
        assertEquals(500, player.getLocation().getBlockX());
    }
}
