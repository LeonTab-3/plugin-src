package com.leontab.karma;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KarmaPluginTest {

    private ServerMock server;
    private KarmaPlugin plugin;
    private PlayerMock player;
    private PlayerMock helper;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(KarmaPlugin.class);
        player = server.addPlayer("Player");
        helper = server.addPlayer("Helper");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String thank(PlayerMock who, long day) {
        plugin.thank(player, who, day);
        return player.nextMessage();
    }

    @Test
    void onePointADay() {
        assertEquals("§dPlayer thanks Helper!", thank(helper, 100));
        assertEquals("§cYou already thanked somebody today.", thank(server.addPlayer(), 100));
        assertEquals("§cYou thanked this player the last time. Is there nobody else?", thank(helper, 101));
        PlayerMock third = server.addPlayer("Third");
        assertEquals("§dPlayer thanks Third!", thank(third, 101));
        assertEquals("§dPlayer thanks Helper!", thank(helper, 102));
        player.performCommand("karma");
        assertEquals("§aYou have 0 points.", player.nextMessage());
        assertEquals("§eHelper: §f2", player.nextMessage());
    }

    @Test
    void nobodyThanksThemselves() {
        player.performCommand("thank Player");
        assertEquals("§cThis player is not online.", player.nextMessage());
        player.performCommand("thank Nobody");
        assertEquals("§cThis player is not online.", player.nextMessage());
    }
}
