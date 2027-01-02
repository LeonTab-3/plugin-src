package com.leontab.assassins;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AssassinsPluginTest {

    private ServerMock server;
    private AssassinsPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(AssassinsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "assassins.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("assassins");
        friend.performCommand("assassins");
        player.performCommand("assassins start");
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
    void targetsCount() {
        assertEquals(friend, game.targets.get(player.getUniqueId()));
        game.died(friend, player);
        assertEquals(List.of("§a1 of 8 points.", "§4Your target: Friend"), heard(player));
        game.targets.put(player.getUniqueId(), player);
        game.targets.put(friend.getUniqueId(), friend);
        game.died(friend, player);
        assertEquals(List.of("§cThis was the wrong one. You lose a point."), heard(player));
        assertEquals(0, game.points.get(player));
        game.targets.put(friend.getUniqueId(), player);
        game.died(friend, player);
        assertEquals(List.of(), heard(player));
    }

    @Test
    void whoLeavesIsNoTargetAnymore() {
        PlayerMock third = server.addPlayer("Third");
        game.points.put(third, 0);
        game.targets.put(third.getUniqueId(), player);
        game.targets.put(player.getUniqueId(), friend);
        game.targets.put(friend.getUniqueId(), third);
        game.out(friend, "left");
        assertEquals(third, game.targets.get(player.getUniqueId()));
        assertEquals(player, game.targets.get(third.getUniqueId()));
    }
}
