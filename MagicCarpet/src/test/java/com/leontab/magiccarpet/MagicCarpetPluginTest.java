package com.leontab.magiccarpet;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MagicCarpetPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MagicCarpetPlugin plugin = MockBukkit.load(MagicCarpetPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "magiccarpet.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click() {
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItem(0), null, BlockFace.SELF, EquipmentSlot.HAND));
    }

    private Material at(int x, int y) {
        return player.getWorld().getBlockAt(x, y, 0).getType();
    }

    @Test
    void theCarpetFollows() {
        player.performCommand("magiccarpet");
        player.setLocation(new Location(player.getWorld(), 0.5, 40, 0.5));
        player.getWorld().getBlockAt(6, 39, 0).setType(Material.STONE);
        click();
        assertEquals(Material.PURPLE_STAINED_GLASS, at(1, 39));
        Location next = new Location(player.getWorld(), 5.5, 40, 0.5);
        server.getPluginManager().callEvent(new PlayerMoveEvent(player, player.getLocation(), next));
        assertEquals(Material.AIR, at(1, 39));
        assertEquals(Material.PURPLE_STAINED_GLASS, at(5, 39));
        assertEquals(Material.STONE, at(6, 39));
        click();
        assertEquals(Material.AIR, at(5, 39));
        assertEquals(Material.STONE, at(6, 39));
    }

    @Test
    void nobodyMinesTheGlass() {
        player.performCommand("magiccarpet");
        player.setLocation(new Location(player.getWorld(), 0.5, 40, 0.5));
        click();
        BlockBreakEvent event = new BlockBreakEvent(player.getWorld().getBlockAt(0, 39, 0), player);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
        server.getPluginManager().callEvent(new PlayerToggleSneakEvent(player, true));
        assertEquals(Material.AIR, at(0, 39));
        assertEquals(Material.PURPLE_STAINED_GLASS, at(0, 38));
    }
}
