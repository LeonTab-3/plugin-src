package com.leontab.microgames;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.player.PlayerToggleSprintEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MicroGamesPluginTest {

    private ServerMock server;
    private MicroGamesPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(MicroGamesPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "microgames.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("microgames");
        friend.performCommand("microgames");
        player.performCommand("microgames start");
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
    void onlyTheRightActionCounts() {
        game.next(Game.Task.SNEAK);
        server.getPluginManager().callEvent(new PlayerToggleSneakEvent(player, true));
        server.getPluginManager().callEvent(new PlayerToggleSprintEvent(friend, true));
        heard(player);
        heard(friend);
        game.count();
        assertEquals(List.of("§a1 of 10 points."), heard(player));
        assertEquals(List.of("§cNo point this time."), heard(friend));
    }

    @Test
    void waitingIsATaskToo() {
        game.next(Game.Task.WAIT);
        server.getPluginManager().callEvent(new PlayerToggleSneakEvent(player, true));
        heard(player);
        heard(friend);
        game.count();
        assertEquals(List.of("§cNo point this time."), heard(player));
        assertEquals(List.of("§a1 of 10 points."), heard(friend));
    }
}
