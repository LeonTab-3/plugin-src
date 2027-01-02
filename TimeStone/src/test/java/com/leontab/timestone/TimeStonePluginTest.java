package com.leontab.timestone;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimeStonePluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        TimeStonePlugin plugin = MockBukkit.load(TimeStonePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "timestone.give", true);
        player.performCommand("timestone");
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void use() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItem(0), null, BlockFace.SELF, EquipmentSlot.HAND));
    }

    @Test
    void theOldPlaceComesBack() {
        Location start = player.getLocation();
        server.getScheduler().performTicks(100);
        player.teleport(start.clone().add(30, 0, 0));
        player.setHealth(3);
        server.getScheduler().performTicks(40);
        use();
        assertEquals(start.getX(), player.getLocation().getX());
        assertEquals(20, player.getHealth());
        use();
        assertNull(player.nextMessage());
        server.getScheduler().performTicks(20);
        use();
        assertTrue(player.nextMessage().startsWith("§cWait "));
    }

    @Test
    void deathIsNotTakenBack() {
        Location start = player.getLocation();
        server.getScheduler().performTicks(100);
        player.setHealth(0);
        player.respawn();
        player.teleport(start.clone().add(30, 0, 0));
        player.performCommand("timestone");
        player.nextMessage();
        use();
        assertEquals(start.getX() + 30, player.getLocation().getX());
    }
}
