package com.leontab.wirelessredstone;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.block.SignChangeEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WirelessRedstonePluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(WirelessRedstonePlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyAirBecomesATorch() {
        Block block = player.getWorld().getBlockAt(5, 20, 5);
        WirelessRedstonePlugin.setTorch(block, true);
        assertEquals(Material.REDSTONE_TORCH, block.getType());
        WirelessRedstonePlugin.setTorch(block, false);
        assertEquals(Material.AIR, block.getType());
        block.setType(Material.STONE);
        WirelessRedstonePlugin.setTorch(block, true);
        WirelessRedstonePlugin.setTorch(block, false);
        assertEquals(Material.STONE, block.getType());
    }

    @Test
    void signsChooseAChannel() {
        Block block = player.getWorld().getBlockAt(5, 20, 5);
        server.getPluginManager().callEvent(new SignChangeEvent(block, player,
                new String[]{"[Send]", " Door ", "", ""}));
        assertEquals("§aThis sign uses the channel door.", player.nextMessage());
        server.getPluginManager().callEvent(new SignChangeEvent(block, player, new String[]{"[Send]", "", "", ""}));
        assertNull(player.nextMessage());
    }
}
