package com.leontab.cakerace;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CakeRacePluginTest {

    private ServerMock server;
    private CakeRacePlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(CakeRacePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "cakerace.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("cakerace");
        friend.performCommand("cakerace");
        player.performCommand("cakerace start");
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
    void theFastestWins() {
        Block cake = game.cake(player);
        assertEquals(Material.CAKE, cake.getType());
        for (int i = 0; i < 50; i++) {
            game.eat(friend, cake);
        }
        assertEquals(0, game.points.get(friend));
        for (int i = 0; i < 21; i++) {
            game.eat(player, cake);
        }
        assertTrue(heard(friend).contains("§6Player won Cake Race!"));
        assertEquals(Material.AIR, cake.getType());
    }

    @Test
    void everybodyHasAnOwnCake() {
        assertNotEquals(game.cake(player), game.cake(friend));
        game.eat(player, game.cake(player));
        game.eat(friend, game.cake(friend));
        game.eat(friend, game.cake(friend));
        assertEquals(1, game.points.get(player));
        assertEquals(2, game.points.get(friend));
        game.end();
        assertEquals(Material.AIR, game.cake(player).getType());
    }
}
