package com.leontab.tugofwar;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TugOfWarPluginTest {

    private ServerMock server;
    private TugOfWarPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(TugOfWarPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "tugofwar.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("tugofwar");
        friend.performCommand("tugofwar");
        player.performCommand("tugofwar start");
        game = plugin.game;
        heard(player);
        heard(friend);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private static List<String> heard(PlayerMock who) {
        List<String> texts = new ArrayList<>();
        for (String text = who.nextMessage(); text != null; text = who.nextMessage()) {
            texts.add(text);
        }
        return texts;
    }

    @Test
    void whoPullsMoreWins() {
        for (int i = 0; i < 10; i++) {
            game.pull(friend);
        }
        for (int i = 0; i < 49; i++) {
            game.pull(player);
        }
        assertTrue(game.isRunning());
        game.pull(player);
        assertTrue(heard(friend).contains("§6Player won Tug of War!"));
    }

    @Test
    void itEndsWhenNobodyIsLeft() {
        friend.disconnect();
        assertFalse(game.isRunning());
        assertTrue(heard(player).contains("§6Player won Tug of War!"));
    }
}
