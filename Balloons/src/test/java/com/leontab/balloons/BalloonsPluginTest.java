package com.leontab.balloons;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Snowball;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BalloonsPluginTest {

    private ServerMock server;
    private BalloonsPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BalloonsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "balloons.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("balloons");
        friend.performCommand("balloons");
        player.performCommand("balloons start");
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

    private Block at(int x, int y, int z) {
        return game.sky().getBlock().getRelative(x - 10, y, z);
    }

    private void hit(Block block) {
        Snowball ball = player.getWorld().spawn(player.getLocation(), Snowball.class);
        ball.setShooter(player);
        server.getPluginManager().callEvent(new ProjectileHitEvent(ball, block));
    }

    @Test
    void balloonsRise() {
        game.rise(5, 3, Material.GOLD_BLOCK);
        server.getScheduler().performTicks(40);
        assertEquals(Material.AIR, at(5, 0, 3).getType());
        assertEquals(Material.GOLD_BLOCK, at(5, 2, 3).getType());
        hit(at(5, 2, 3));
        assertEquals(List.of("§a5 of 25 points."), heard(player));
        hit(at(5, 2, 3));
        assertEquals(List.of(), heard(player));
    }

    @Test
    void theyDisappearAtTheTop() {
        game.rise(5, 3, Material.GOLD_BLOCK);
        server.getScheduler().performTicks(20 * 19);
        for (int y = 0; y < 25; y++) {
            assertEquals(Material.AIR, at(5, y, 3).getType());
        }
    }
}
