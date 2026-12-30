package com.leontab.lightcycles;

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

class LightCyclesPluginTest {

    private ServerMock server;
    private LightCyclesPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(LightCyclesPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "lightcycles.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("lightcycles");
        friend.performCommand("lightcycles");
        player.performCommand("lightcycles start");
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
    void theWallFollows() {
        Block begin = player.getLocation().getBlock();
        for (int i = 0; i < 6; i++) {
            game.step(player, begin.getRelative(-i, 0, 0));
        }
        assertEquals(Material.RED_STAINED_GLASS, begin.getType());
        assertEquals(Material.RED_STAINED_GLASS, begin.getRelative(-2, 2, 0).getType());
        assertEquals(Material.AIR, begin.getRelative(-3, 0, 0).getType());
    }

    @Test
    void standingStillLoses() {
        Block begin = player.getLocation().getBlock();
        for (int second = 0; second < 5; second++) {
            game.step(player, begin.getRelative(-second, 0, 0));
            server.getScheduler().performTicks(20);
        }
        game.step(player, begin.getRelative(-6, 0, 0));
        server.getScheduler().performTicks(20);
        assertTrue(heard(friend).contains("§eFriend stopped and is out."));
        assertFalse(game.isRunning());
    }
}
