package com.leontab.playerwarps;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerWarpsPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock guest;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        PlayerWarpsPlugin plugin = MockBukkit.load(PlayerWarpsPlugin.class);
        player = server.addPlayer("Player");
        guest = server.addPlayer("Guest");
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 7));
        player.setLocation(new Location(player.getWorld(), 40.5, 5, 0.5));
        player.performCommand("pwarp create shop");
        player.nextMessage();
        guest.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void guestsAreCounted() {
        assertEquals(2, Diamonds.count(player));
        guest.performCommand("pwarp Shop");
        assertEquals("§aWelcome to shop.", guest.nextMessage());
        assertEquals(40.5, guest.getLocation().getX());
        guest.performCommand("pwarp");
        guest.nextMessage();
        assertEquals("§eshop§7 by Player, 1 visitors", guest.nextMessage());
        guest.performCommand("pwarp delete shop");
        assertEquals("§cThis is not your place.", guest.nextMessage());
        player.performCommand("pwarp delete shop");
        assertEquals("§eshop is closed.", player.nextMessage());
    }

    @Test
    void trapsDoNotWork() {
        player.getWorld().getBlockAt(40, 4, 0).setType(Material.LAVA);
        guest.performCommand("pwarp shop");
        assertEquals("§cThis place is not safe right now.", guest.nextMessage());
    }

    @Test
    void aPlaceSurvivesTheFile() {
        Location place = new Location(player.getWorld(), 1.5, -3, 2.25, 90, -12.5f);
        assertEquals(place, PlayerWarpsPlugin.read(PlayerWarpsPlugin.write(place)));
        assertEquals(place, PlayerWarpsPlugin.read(place));
        assertNull(PlayerWarpsPlugin.read("1;2;3;0;0;missing"));
        assertNull(PlayerWarpsPlugin.read(null));
    }
}
