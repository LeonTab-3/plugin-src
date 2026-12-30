package com.leontab.freezetag;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FreezeTagPluginTest {

    private ServerMock server;
    private FreezeTagPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(FreezeTagPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "freezetag.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("freezetag");
        friend.performCommand("freezetag");
        player.performCommand("freezetag start");
        game = plugin.game;
        heard(player);
        heard(friend);
        game.catchers.clear();
        game.catchers.add(player.getUniqueId());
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
    void whenAllAreFrozenTheCatcherWins() {
        game.touch(friend, player);
        assertTrue(game.frozen.isEmpty());
        game.touch(player, friend);
        assertEquals(List.of("§bPlayer froze Friend."), heard(friend));
        server.getScheduler().performOneTick();
        assertTrue(heard(friend).contains("§6Player won Freeze Tag!"));
    }

    @Test
    void theTimeSavesTheOthers() {
        server.getScheduler().performTicks(181 * 20);
        assertTrue(heard(friend).contains("§6Friend won Freeze Tag!"));
    }
}
