package com.leontab.flare;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Firework;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FlarePluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        FlarePlugin plugin = MockBukkit.load(FlarePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "flare.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void othersSeeWhereItIs() {
        PlayerMock other = server.addPlayer("Other");
        player.setLocation(new Location(player.getWorld(), 0, 70, 0));
        other.setLocation(new Location(player.getWorld(), 0, 70, 50));
        player.performCommand("flare");
        player.nextMessage();
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItemInMainHand(), null, BlockFace.SELF, EquipmentSlot.HAND));
        assertEquals("§cPlayer fired a flare, 50 blocks to the north.", other.nextMessage());
        assertEquals("§cYour flare rises into the sky.", player.nextMessage());
        assertTrue(player.getInventory().isEmpty());
        assertEquals(1, player.getWorld().getEntitiesByClass(Firework.class).size());
    }

    @Test
    void allDirectionsAreRight() {
        Location from = new Location(player.getWorld(), 0, 70, 0);
        assertEquals("south", FlarePlugin.wayTo(from, new Location(player.getWorld(), 0, 70, 9)));
        assertEquals("east", FlarePlugin.wayTo(from, new Location(player.getWorld(), 9, 70, 0)));
        assertEquals("west", FlarePlugin.wayTo(from, new Location(player.getWorld(), -9, 70, 1)));
        assertEquals("northeast", FlarePlugin.wayTo(from, new Location(player.getWorld(), 9, 70, -9)));
    }
}
