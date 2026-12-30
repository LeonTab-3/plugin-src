package com.leontab.chatbubbles;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.ArmorStand;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChatBubblesPluginTest {

    private ServerMock server;
    private ChatBubblesPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ChatBubblesPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private List<String> bubbles() {
        return player.getWorld().getEntitiesByClass(ArmorStand.class).stream().map(ArmorStand::getCustomName).toList();
    }

    @Test
    void aNewMessageReplacesTheOldOne() {
        plugin.show(player, "Hello");
        server.getScheduler().performTicks(60);
        plugin.show(player, "Bye");
        server.getScheduler().performTicks(60);
        assertEquals(List.of("Bye"), bubbles());
        server.getScheduler().performTicks(60);
        assertEquals(List.of(), bubbles());
    }

    @Test
    void longMessagesAreCut() {
        assertEquals(60, plugin.shorten("a".repeat(100)).length());
        assertEquals("Hi", plugin.shorten("§cHi"));
        player.setSneaking(true);
        plugin.show(player, "secret");
        assertEquals(List.of(), bubbles());
    }
}
