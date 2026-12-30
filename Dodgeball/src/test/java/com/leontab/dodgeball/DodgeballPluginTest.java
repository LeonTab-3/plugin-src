package com.leontab.dodgeball;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.Snowball;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DodgeballPluginTest {

    private ServerMock server;
    private DodgeballPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DodgeballPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "dodgeball.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("dodgeball");
        friend.performCommand("dodgeball");
        player.performCommand("dodgeball start");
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

    private void hit() {
        Snowball ball = player.getWorld().spawn(player.getLocation(), Snowball.class);
        ball.setShooter(player);
        server.getPluginManager().callEvent(new ProjectileHitEvent(ball, friend));
    }

    @Test
    void threeHitsAreEnough() {
        hit();
        assertEquals(List.of("§cPlayer hit you. Lives: 2"), heard(friend));
        hit();
        hit();
        assertTrue(heard(friend).contains("§6Player won Dodgeball!"));
        assertTrue(player.getInventory().contains(Material.DIAMOND, 5));
    }

    @Test
    void snowballsComeBack() {
        server.getScheduler().performTicks(20 * 10);
        assertTrue(player.getInventory().contains(Material.SNOWBALL, 5));
        assertFalse(player.getInventory().contains(Material.SNOWBALL, 6));
    }
}
