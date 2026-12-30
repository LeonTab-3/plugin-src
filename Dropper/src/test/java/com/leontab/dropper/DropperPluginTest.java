package com.leontab.dropper;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class DropperPluginTest {

    private ServerMock server;
    private DropperPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DropperPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "dropper.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("dropper");
        friend.performCommand("dropper");
        player.performCommand("dropper start");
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

    private void land() {
        player.setLocation(player.getLocation().subtract(0, 40, 0));
        game.landed(player);
    }

    @Test
    void threeLevelsWin() {
        game.landed(player);
        assertEquals(List.of(), heard(friend));
        land();
        assertEquals(List.of("§aPlayer finished level 1."), heard(friend));
        land();
        land();
        assertTrue(heard(friend).contains("§6Player won Dropper!"));
    }

    @Test
    void thereAlwaysIsAWay() {
        for (int seed = 0; seed < 200; seed++) {
            int blocked = Game.obstacle(new Random(seed)).size();
            assertTrue(blocked > 0 && blocked <= 81 * 4 / 5, "" + blocked);
        }
    }
}
