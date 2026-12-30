package com.leontab.quake;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuakePluginTest {

    private ServerMock server;
    private QuakePlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(QuakePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "quake.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("quake");
        friend.performCommand("quake");
        player.performCommand("quake start");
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
    void killsWinTheRound() {
        plugin.getConfig().set("kills-to-win", 2);
        game.hit(player, friend);
        assertEquals(List.of("§cPlayer shot Friend.", "§a1 of 2 points."), heard(player));
        game.hit(player, friend);
        assertTrue(heard(friend).contains("§6Player won Quake!"));
        assertFalse(game.isRunning());
        assertTrue(player.getInventory().contains(Material.DIAMOND, 5));
        assertTrue(friend.getInventory().isEmpty());
    }

    @Test
    void theGunHasToReload() {
        assertTrue(game.mayShoot(player, 10_000));
        assertFalse(game.mayShoot(player, 11_000));
        assertTrue(game.mayShoot(player, 11_200));
        assertTrue(game.mayShoot(friend, 11_000));
    }

    @Test
    void leavingEndsTheRound() {
        server.getPluginManager().callEvent(new PlayerQuitEvent(friend, ""));
        assertTrue(heard(player).contains("§6Player won Quake!"));
    }
}
