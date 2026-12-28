package com.leontab.seats;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SeatsPluginTest {

    private ServerMock server;
    private SeatsPlugin plugin;
    private PlayerMock player;
    private Block stairs;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SeatsPlugin.class);
        player = server.addPlayer("Player");
        stairs = player.getWorld().getBlockAt(0, 50, 0);
        stairs.setType(Material.OAK_STAIRS);
        player.setLocation(new Location(player.getWorld(), 1, 50, 1));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click(PlayerMock player) {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, null, stairs,
                BlockFace.UP, EquipmentSlot.HAND));
    }

    @Test
    void playerSitsAndStandsUp() {
        click(player);
        assertTrue(player.isInsideVehicle());
        assertTrue(plugin.isTaken(stairs));
        player.leaveVehicle();
        server.getScheduler().performTicks(20);
        assertFalse(plugin.isTaken(stairs));
    }

    @Test
    void oneSeatIsForOnePlayer() {
        PlayerMock other = server.addPlayer("Other");
        other.setLocation(player.getLocation());
        click(player);
        click(other);
        assertFalse(other.isInsideVehicle());
    }

    @Test
    void upsideDownStairsAreNoSeat() {
        Stairs data = (Stairs) stairs.getBlockData();
        data.setHalf(Bisected.Half.TOP);
        stairs.setBlockData(data);
        click(player);
        assertFalse(player.isInsideVehicle());
    }

    @Test
    void sneakingPlayersDoNotSit() {
        player.setSneaking(true);
        click(player);
        assertFalse(player.isInsideVehicle());
    }

    @Test
    void breakingTheStairsRemovesTheSeat() {
        click(player);
        server.getPluginManager().callEvent(new BlockBreakEvent(stairs, player));
        assertFalse(player.isInsideVehicle());
        assertFalse(plugin.isTaken(stairs));
    }
}
