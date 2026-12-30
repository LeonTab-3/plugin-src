package com.leontab.doorbells;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.block.SignChangeEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DoorbellsPluginTest {

    private ServerMock server;
    private DoorbellsPlugin plugin;
    private PlayerMock player;
    private PlayerMock guest;
    private Block button;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DoorbellsPlugin.class);
        player = server.addPlayer("Player");
        guest = server.addPlayer("Guest");
        button = player.getWorld().getBlockAt(5, 6, 5);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theOwnerHearsIt() {
        plugin.ring(guest, button, player.getUniqueId(), 1000);
        assertEquals("§aDing dong!", guest.nextMessage());
        assertEquals("§6Guest rings at your door (5 6 5).", player.nextMessage());
        plugin.ring(guest, button, player.getUniqueId(), 3000); // Too often
        assertNull(player.nextMessage());
        plugin.ring(guest, button, player.getUniqueId(), 6000);
        assertNotNull(player.nextMessage());
        plugin.ring(guest, button, UUID.randomUUID(), 20_000);
        guest.nextMessage();
        assertEquals("§eNobody is at home.", guest.nextMessage());
    }

    @Test
    void theSignGetsAName() {
        button.setType(Material.OAK_SIGN);
        SignChangeEvent event = new SignChangeEvent(button, player, new String[]{"[bell]", "", "", ""});
        server.getPluginManager().callEvent(event);
        assertEquals("§1[Bell]", event.getLine(0));
        assertEquals("Player", event.getLine(1));
    }
}
