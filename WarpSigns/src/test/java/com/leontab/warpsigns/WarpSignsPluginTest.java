package com.leontab.warpsigns;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.block.SignChangeEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WarpSignsPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Block block;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        WarpSignsPlugin plugin = MockBukkit.load(WarpSignsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "warpsigns.create", true);
        block = player.getWorld().getBlockAt(3, 10, 3);
        block.setType(Material.OAK_SIGN);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String write(PlayerMock who, String line) {
        SignChangeEvent event = new SignChangeEvent(block, who, new String[]{line, "", "", ""});
        server.getPluginManager().callEvent(event);
        server.getScheduler().performOneTick();
        return event.getLine(0);
    }

    @Test
    void aTargetIsNeeded() {
        assertEquals("", write(player, "[warp]"));
        assertEquals("§cStand at the target and use /warpsign first.", player.nextMessage());
        assertEquals("Hello", write(player, "Hello"));
        player.performCommand("warpsign");
        player.nextMessage();
        assertEquals("§1[Warp]", write(player, "[Warp]"));
    }

    @Test
    void placesAreSaved() {
        Location location = new Location(player.getWorld(), 1.5, 70, -8.25, 90, 10);
        assertEquals(location, WarpSignsPlugin.read(WarpSignsPlugin.write(location)));
        assertNull(WarpSignsPlugin.read("1;2;3;4;5;nowhere"));
    }
}
