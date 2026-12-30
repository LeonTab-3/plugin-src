package com.leontab.numberguess;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class NumberGuessPluginTest {

    private ServerMock server;
    private NumberGuessPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(NumberGuessPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "numberguess.start", true);
        plugin.start(42);
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String write(String text) {
        server.getPluginManager().callEvent(new AsyncPlayerChatEvent(false, player, text, new HashSet<>()));
        server.getScheduler().performOneTick();
        return player.nextMessage();
    }

    @Test
    void theServerHelps() {
        assertEquals("§b100: my number is lower.", write("100"));
        assertEquals("§b7: my number is higher.", write("7"));
        assertNull(write("hello"));
        assertEquals("§aPlayer found it: 42!", write("42"));
        assertTrue(player.getInventory().contains(Material.DIAMOND));
        assertNull(write("42"));
    }

    @Test
    void theTimeEnds() {
        server.getScheduler().performTicks(2400);
        assertEquals("§eNobody found the number 42.", player.nextMessage());
    }
}
