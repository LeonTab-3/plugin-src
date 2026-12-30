package com.leontab.quietchat;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class QuietChatPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock other;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        QuietChatPlugin plugin = MockBukkit.load(QuietChatPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "quietchat.team", true);
        other = server.addPlayer("Other");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Set<Player> readers(PlayerMock who) {
        AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(false, who, "Hi",
                new HashSet<>(server.getOnlinePlayers()));
        server.getPluginManager().callEvent(event);
        return event.getRecipients();
    }

    @Test
    void quietPlayersReadNothing() {
        player.performCommand("quietchat");
        assertEquals(Set.of(other), readers(other));
        assertEquals(Set.of(player, other), readers(player));
        assertEquals(Set.of(player, other), readers(other));
    }

    @Test
    void theTeamIsHeard() {
        other.performCommand("quietchat");
        assertEquals(Set.of(player, other), readers(player));
    }
}
