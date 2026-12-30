package com.leontab.commandcosts;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandCostsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        CommandCostsPlugin plugin = MockBukkit.load(CommandCostsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean isStopped(String message) {
        PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(player, message);
        server.getPluginManager().callEvent(event);
        return event.isCancelled();
    }

    @Test
    void theSecondTimePays() {
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 1));
        assertFalse(isStopped("/help"));
        assertTrue(isStopped("/rtp"));
        assertEquals("§eThis costs 1 diamonds. Enter it again to pay.", player.nextMessage());
        assertTrue(isStopped("/tpa Bob"));
        assertTrue(isStopped("/rtp"));
        assertFalse(isStopped("/RTP") && isStopped("/rtp"));
        assertTrue(isStopped("/rtp"));
    }

    @Test
    void withoutDiamondsNothingHappens() {
        isStopped("/rtp");
        player.nextMessage();
        assertTrue(isStopped("/rtp"));
        assertEquals("§cYou need 1 diamonds.", player.nextMessage());
    }
}
